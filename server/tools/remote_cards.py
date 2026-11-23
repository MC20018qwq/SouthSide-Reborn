#!/usr/bin/env python3
"""Issue/recover Southside card batches over SSH; Python 3.10+ and Paramiko locally."""
import argparse
import base64
import getpass
import hashlib
import json
import os
from pathlib import Path
import re
import secrets
import shlex
import shutil
import stat
import subprocess
import sys
import time
from datetime import datetime, timedelta, timezone
from urllib.parse import unquote, urlsplit

CARD = re.compile(r"SS-[0-9A-F]{32}")
BATCH = re.compile(r"[A-Za-z0-9][A-Za-z0-9_-]{0,79}")
REMOTE_ROOT = "/root/.southside-card-batches"
WINDOWS_ROOT = "C:/Southside"


def save_json(path, data):
    temporary = path.with_suffix(path.suffix + ".tmp")
    with temporary.open("w", encoding="utf-8", newline="\n") as stream:
        json.dump(data, stream, ensure_ascii=False, indent=2)
        stream.write("\n")
        stream.flush()
        os.fsync(stream.fileno())
    temporary.replace(path)


def database_environment(service_environment):
    url = urlsplit(service_environment["SOUTHSIDE_DB_URL"].removeprefix("jdbc:"))
    # Do not accidentally verify against a different schema/host than JDBC uses.
    if url.scheme != "postgresql" or not url.hostname or not url.path or url.query:
        raise RuntimeError("Expected a single-host PostgreSQL JDBC URL without query parameters.")
    return {
        "PATH": "/usr/bin:/bin", "PGHOST": url.hostname,
        "PGPORT": str(url.port or 5432), "PGDATABASE": unquote(url.path[1:]),
        "PGUSER": service_environment["SOUTHSIDE_DB_USER"],
        "PGPASSWORD": service_environment["SOUTHSIDE_DB_PASSWORD"],
        "PGCONNECT_TIMEOUT": "10", "PGOPTIONS": "-c statement_timeout=30000",
    }


def run_worker(directory):
    """Runs on the Linux server using only the Python standard library."""
    os.umask(0o077)
    directory = Path(directory)
    # Exclusive marker prevents a second invocation from issuing the same batch twice.
    try:
        with (directory / "started").open("x"):
            pass
    except FileExistsError:
        return 1
    report = {"state": "running", "issued": False, "verified": False}
    save_json(directory / "status.json", report)
    try:
        request = json.loads((directory / "request.json").read_text(encoding="utf-8"))
        service = request["service"]
        properties = subprocess.check_output(
            ["systemctl", "show", service, "-p", "MainPID", "-p", "WorkingDirectory", "-p", "ActiveState"],
            text=True, timeout=10,
        )
        properties = dict(line.split("=", 1) for line in properties.splitlines() if "=" in line)
        pid = int(properties["MainPID"])
        if properties.get("ActiveState") != "active" or pid <= 0:
            raise RuntimeError("The auth service must be running so its database configuration can be reused.")
        entries = Path(f"/proc/{pid}/environ").read_bytes().split(b"\0")
        environment = dict(os.fsdecode(value).split("=", 1) for value in entries if b"=" in value)
        pg_environment = database_environment(environment)
        if shutil.which("psql") is None:
            raise RuntimeError("psql is required on the server to verify issued cards.")
        # Reuse the exact Java runtime used by the live service.
        java = Path(f"/proc/{pid}/exe").resolve()
        environment["JAVA_HOME"] = str(java.parent.parent)
        launcher = Path(request["launcher"])
        command = [str(launcher), "issue-card", request["duration"], str(request["count"])]
        with (directory / "issuance.stdout").open("xb") as output, (directory / "issuance.stderr").open("xb") as errors:
            result = subprocess.run(command, cwd=properties["WorkingDirectory"], env=environment,
                                    stdout=output, stderr=errors, timeout=120)
            output.flush()
            os.fsync(output.fileno())
        lines = (directory / "issuance.stdout").read_text(encoding="utf-8").splitlines()
        cards = [line.strip() for line in lines if CARD.fullmatch(line.strip())]
        if cards:
            with (directory / "cards.txt").open("x", encoding="utf-8", newline="\n") as output:
                output.write("\n".join(cards) + "\n")
                output.flush()
                os.fsync(output.fileno())
        report.update(issued=bool(cards), count=len(cards), duration=request["duration"], returncode=result.returncode)
        save_json(directory / "status.json", report)
        if result.returncode != 0 or len(cards) != request["count"] or len(set(cards)) != len(cards):
            raise RuntimeError("Issuance did not return the expected unique cards; keep this batch and inspect issuance.stderr/stdout. Do not automatically reissue.")
        hashes = [hashlib.sha256(card.encode("utf-8")).hexdigest() for card in cards]
        values = ",".join("('" + digest + "')" for digest in hashes)
        duration = "c.duration_days IS NULL" if request["duration"] == "forever" else "c.duration_days=" + str(int(request["duration"]))
        query = (
            "WITH batch(digest) AS (VALUES " + values + ") "
            "SELECT COUNT(c.digest), "
            "COUNT(*) FILTER (WHERE c.digest IS NOT NULL AND " + duration + "), "
            "COUNT(*) FILTER (WHERE c.digest IS NOT NULL AND c.used_by IS NULL AND c.redeemed_at IS NULL) "
            "FROM batch b LEFT JOIN activation_cards c ON c.digest=b.digest;"
        )
        with (directory / "verification.stderr").open("xb") as errors:
            result = subprocess.run(["psql", "-X", "-A", "-t", "-w", "-v", "ON_ERROR_STOP=1"],
                                    input=query, text=True, stdout=subprocess.PIPE, stderr=errors,
                                    env=pg_environment, timeout=40)
        if result.returncode != 0:
            raise RuntimeError("Cards were saved, but database verification failed; see verification.stderr.")
        matched, correct_duration, unused = map(int, result.stdout.strip().split("|"))
        report.update(matched=matched, correct_duration=correct_duration, unused=unused)
        if (matched, correct_duration, unused) != (request["count"],) * 3:
            raise RuntimeError("Cards were saved, but database counts did not match the requested batch.")
        report.update(state="complete", verified=True)
    except Exception as error:
        report.update(state="failed", error=str(error))
    save_json(directory / "status.json", report)
    return 0 if report["verified"] else 1


def positive_count(value):
    number = int(value)
    if not 1 <= number <= 10000:
        raise argparse.ArgumentTypeError("count must be 1..10000")
    return number


def duration_value(value):
    value = value.strip().lower()
    if value == "forever":
        return value
    try:
        number = int(value.removesuffix("d"))
        if 1 <= number <= 36500:
            return str(number)
    except ValueError:
        pass
    raise argparse.ArgumentTypeError("days must be forever or 1..36500 (30d and 1d are accepted)")


def read_remote_json(sftp, path):
    with sftp.open(path, "rb") as stream:
        return json.loads(stream.read().decode("utf-8-sig"))


def download_cards(sftp, remote, output):
    with sftp.open(remote + "/cards.txt", "rb") as stream:
        content = stream.read()
    cards = content.decode("utf-8").splitlines()
    if not cards or not all(CARD.fullmatch(card) for card in cards) or len(set(cards)) != len(cards):
        raise RuntimeError("Remote cards.txt is incomplete or malformed; raw output is retained on the server.")
    output.parent.mkdir(parents=True, exist_ok=True)
    if output.exists():
        if output.read_bytes() != content:
            raise RuntimeError("Output already contains different data; choose a different --output path.")
    else:
        with output.open("xb") as stream:
            stream.write(content)
            stream.flush()
            os.fsync(stream.fileno())
    return len(cards)


def powershell_literal(value):
    if any(char in value for char in ('\0', '\r', '\n')):
        raise ValueError("Invalid Windows path or argument")
    return "'" + value.replace("'", "''") + "'"


def run_powershell(client, script):
    script = "$ErrorActionPreference='Stop'; $ProgressPreference='SilentlyContinue'; " + script
    encoded = base64.b64encode(script.encode("utf-16le")).decode("ascii")
    _, stdout, stderr = client.exec_command(
        "powershell.exe -NoProfile -NonInteractive -ExecutionPolicy Bypass -EncodedCommand " + encoded,
        timeout=30,
    )
    output = stdout.read().decode("utf-8-sig", errors="replace")
    errors = stderr.read().decode("utf-8-sig", errors="replace")
    if stdout.channel.recv_exit_status() != 0:
        raise RuntimeError("Remote Windows operation failed: " + (errors or output)[-2500:])
    return output


def start_windows_batch(client, sftp, remote, batch_id, request):
    parent = remote.rsplit("/", 1)[0]
    # Administrator and SYSTEM only, before any request or card file is written.
    run_powershell(client, "$directory=" + powershell_literal(parent) + r"; New-Item -ItemType Directory -Path $directory -Force | Out-Null; & icacls $directory /inheritance:r /grant:r '*S-1-5-32-544:(OI)(CI)F' '*S-1-5-18:(OI)(CI)F' | Out-Null; if ($LASTEXITCODE -ne 0) { throw 'Batch directory permissions failed' }")
    sftp.mkdir(remote)
    sftp.put(str(Path(__file__).with_name("remote_cards_worker.ps1")), remote + "/worker.ps1")
    with sftp.open(remote + "/request.json", "w") as stream:
        stream.write(json.dumps(request))
    # Task Scheduler survives SSH termination; no password is stored in the task.
    arguments = "-NoProfile -NonInteractive -ExecutionPolicy Bypass -File " + '"' + remote + '/worker.ps1" -Directory "' + remote + '"'
    script = (
        "$name=" + powershell_literal("SouthsideCards-" + batch_id) + "; "
        "$action=New-ScheduledTaskAction -Execute 'powershell.exe' -Argument " + powershell_literal(arguments) + "; "
        "$principal=New-ScheduledTaskPrincipal -UserId 'SYSTEM' -LogonType ServiceAccount -RunLevel Highest; "
        "$settings=New-ScheduledTaskSettingsSet -ExecutionTimeLimit (New-TimeSpan -Minutes 5) -MultipleInstances IgnoreNew; "
        "Register-ScheduledTask -TaskName $name -Action $action -Principal $principal -Settings $settings | Out-Null; "
        "Start-ScheduledTask -TaskName $name"
    )
    run_powershell(client, script)


def start_linux_batch(client, sftp, remote, request):
    try:
        sftp.mkdir(REMOTE_ROOT, mode=0o700)
    except OSError:
        if not stat.S_ISDIR(sftp.stat(REMOTE_ROOT).st_mode):
            raise
    sftp.chmod(REMOTE_ROOT, 0o700)
    sftp.mkdir(remote, mode=0o700)
    sftp.put(str(Path(__file__).resolve()), remote + "/worker.py")
    sftp.chmod(remote + "/worker.py", 0o600)
    with sftp.open(remote + "/request.json", "w") as stream:
        stream.write(json.dumps(request))
    sftp.chmod(remote + "/request.json", 0o600)
    shell = ("umask 077; nohup python3 " + shlex.quote(remote + "/worker.py") +
             " _run-batch " + shlex.quote(remote) + " </dev/null >" +
             shlex.quote(remote + "/worker.log") + " 2>&1 &")
    _, stdout, _ = client.exec_command(shell, timeout=15)
    if stdout.channel.recv_exit_status() != 0:
        raise RuntimeError("Remote worker could not be started; recover/check this batch before issuing another.")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    for name in ("issue", "recover"):
        command = commands.add_parser(name)
        command.add_argument("--host", default="10.10.10.5")
        command.add_argument("--port", type=int, default=22)
        command.add_argument("--user", default="Administrator")
        command.add_argument("--platform", choices=("windows", "linux"), default="windows")
        command.add_argument("--root", default=WINDOWS_ROOT, help="Windows server installation directory")
        command.add_argument("--key", type=Path, help="Optional SSH private key; otherwise prompt for password")
        command.add_argument("--output", type=Path, help="TXT destination; default is the repository's ignored .local-auth/cards directory")
        command.add_argument("--wait", type=int, default=180, help="Seconds to wait for the remote batch")
        if name == "issue":
            command.add_argument("--count", type=positive_count, default=100)
            command.add_argument("--days", type=duration_value, default="forever")
            command.add_argument("--service", help="Defaults to SouthsideAuth on Windows, southside-auth.service on Linux")
            command.add_argument("--launcher", default="/opt/southside/bin/southside-auth-server")
        else:
            command.add_argument("batch_id")
    args = parser.parse_args()
    if args.wait < 1:
        parser.error("--wait must be positive")
    if args.platform == "linux" and args.user != "root":
        parser.error("This deployment helper requires root to read the running service configuration.")
    batch_id = (datetime.now(timezone(timedelta(hours=8))).strftime("%Y%m%d-%H%M%S") + "-" + secrets.token_hex(4)) if args.command == "issue" else args.batch_id
    if not BATCH.fullmatch(batch_id):
        parser.error("Invalid batch ID")
    args.root = args.root.replace("\\", "/").rstrip("/")
    if args.platform == "windows" and (not re.match(r"^[A-Za-z]:/", args.root) or any(c in args.root for c in '"\r\n\0')):
        parser.error("--root must be an absolute Windows path without quotes or control characters")
    remote_root = args.root + "/card-batches" if args.platform == "windows" else REMOTE_ROOT
    remote = remote_root + "/" + batch_id
    default_output = Path(__file__).resolve().parents[2] / ".local-auth" / "cards" / (batch_id + ".txt")
    output = (args.output or default_output).resolve()
    receipt = output.with_suffix(output.suffix + ".batch.json")
    if args.command == "issue" and (output.exists() or receipt.exists()):
        parser.error("Output or batch receipt already exists; choose a new output filename.")
    try:
        import paramiko
    except ImportError:
        parser.exit(1, "Install the SSH dependency: python -m pip install paramiko\n")
    client = paramiko.SSHClient()
    client.load_system_host_keys()
    # Keep Paramiko's RejectPolicy. Establish the host key with OpenSSH first.
    options = {"hostname": args.host, "port": args.port, "username": args.user,
               "timeout": 12, "auth_timeout": 30, "banner_timeout": 15,
               "allow_agent": False, "look_for_keys": False}
    if args.key:
        options["key_filename"] = str(args.key.resolve())
    else:
        options["password"] = getpass.getpass(f"SSH password for {args.user}@{args.host}: ")
    print("Batch:", batch_id, flush=True)
    print("TXT:", output, flush=True)
    try:
        client.connect(**options)
        client.get_transport().set_keepalive(15)
        with client.open_sftp() as sftp:
            sftp.get_channel().settimeout(30)
            if args.command == "issue":
                output.parent.mkdir(parents=True, exist_ok=True)
                save_json(receipt, {"batch_id": batch_id, "host": args.host, "port": args.port,
                                   "user": args.user, "platform": args.platform, "root": args.root,
                                   "remote_directory": remote, "output": str(output),
                                   "count": args.count, "duration": args.days})
                request = {"count": args.count, "duration": args.days, "platform": args.platform,
                           "service": args.service or ("SouthsideAuth" if args.platform == "windows" else "southside-auth.service"),
                           "root": args.root, "launcher": args.launcher}
                if args.platform == "windows":
                    start_windows_batch(client, sftp, remote, batch_id, request)
                else:
                    start_linux_batch(client, sftp, remote, request)
            request = read_remote_json(sftp, remote + "/request.json")
            deadline = time.monotonic() + args.wait
            saved = False
            while time.monotonic() < deadline:
                try:
                    report = read_remote_json(sftp, remote + "/status.json")
                except FileNotFoundError:
                    report = {"state": "starting"}
                if report.get("issued") and not saved:
                    count = download_cards(sftp, remote, output)
                    saved = True
                    print(f"Saved {count} cards locally; checking database result.", flush=True)
                if report["state"] == "complete":
                    if not report.get("verified") or not saved or count != request["count"]:
                        raise RuntimeError("Batch completion data is inconsistent; inspect the remote batch.")
                    save_json(receipt, {"batch_id": batch_id, "host": args.host, "port": args.port,
                                       "user": args.user, "remote_directory": remote, "output": str(output),
                                       "count": request["count"], "duration": request["duration"],
                                       "verification": report})
                    print(f"SUCCESS: {count} cards, duration={request['duration']}, database matched={report['matched']}, unused={report['unused']}.")
                    print("Remote recovery copy:", remote + "/cards.txt")
                    return 0
                if report["state"] == "failed":
                    raise RuntimeError(report.get("error", "Remote worker failed."))
                time.sleep(2)
            raise TimeoutError("Remote work may still be running. Use recover; it never issues another batch.")
    except (Exception, KeyboardInterrupt) as error:
        print("ERROR:", str(error) or "Interrupted", file=sys.stderr)
        print("Batch retained at:", remote, file=sys.stderr)
        print("Recovery command:", shlex.join(["python", str(Path(__file__).resolve()), "recover", batch_id,
              "--host", args.host, "--port", str(args.port), "--user", args.user,
              "--platform", args.platform, "--root", args.root, "--output", str(output)]), file=sys.stderr)
        return 1
    finally:
        client.close()


if __name__ == "__main__":
    if len(sys.argv) == 3 and sys.argv[1] == "_run-batch":
        sys.exit(run_worker(sys.argv[2]))
    sys.exit(main())
