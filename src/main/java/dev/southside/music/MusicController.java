package dev.southside.music;

import dev.southside.Southside;
import dev.southside.music.netease.NeteaseClient;
import dev.southside.music.player.MusicPlayer;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 播放控制：队列、搜索、随机/循环、音量，以及网易云二维码登录。
 * 行为对齐 package 客户端的 MusicController，数据走直连官方接口。
 */
public final class MusicController {
    public enum LoadState { IDLE, LOADING, ERROR }

    public enum LoginState { OFF, LOADING, WAIT_SCAN, WAIT_CONFIRM, EXPIRED, LOGGED_IN }

    private static final MusicController INSTANCE = new MusicController();
    private static final String DEFAULT_PLAYLIST = "3778678";

    public static MusicController get() {
        return INSTANCE;
    }

    private final NeteaseClient client = new NeteaseClient();
    private final AtomicLong playRequest = new AtomicLong();
    private final AtomicBoolean defaultLoaded = new AtomicBoolean();

    private volatile List<NeteaseClient.Song> results = List.of();
    private volatile String keywords = "";
    private volatile LoadState state = LoadState.IDLE;
    private volatile String error;
    private volatile int currentIndex = -1;
    private volatile String resolvingSongId;

    public volatile boolean shuffle;
    public volatile boolean loop;
    public volatile int volume = 80;

    public volatile LoginState loginState = LoginState.OFF;
    public volatile String nickname;
    public volatile String avatarUrl;
    public volatile String qrKey;
    private volatile boolean polling;

    private MusicController() {
        MusicPlayer.INSTANCE.setEndCallback(this::onSongEnd);
    }

    public LoadState getState() { return state; }
    public String getError() { return error; }
    public String getKeywords() { return keywords; }
    public List<NeteaseClient.Song> getResults() { return results; }
    public int getCurrentIndex() { return currentIndex; }

    public NeteaseClient.Song getCurrentSong() {
        List<NeteaseClient.Song> songs = results;
        return currentIndex >= 0 && currentIndex < songs.size() ? songs.get(currentIndex) : null;
    }

    /** 首次打开页面时加载默认热歌榜 */
    public void ensureLoaded() {
        if (!defaultLoaded.compareAndSet(false, true)) return;
        if (results.isEmpty()) loadPlaylist();
    }

    public void loadPlaylist() {
        state = LoadState.LOADING;
        error = null;
        client.playlistTracks(DEFAULT_PLAYLIST, 50).whenComplete((songs, err) -> {
            if (err != null) fail(err);
            else complete(songs);
        });
    }

    public void search(String query) {
        keywords = query;
        state = LoadState.LOADING;
        error = null;
        client.search(query, 50).whenComplete((songs, err) -> {
            if (err != null) fail(err);
            else complete(songs);
        });
    }

    public void setKeywords(String value) {
        this.keywords = value;
    }

    private void complete(List<NeteaseClient.Song> songs) {
        results = songs == null ? List.of() : List.copyOf(songs);
        currentIndex = -1;
        state = LoadState.IDLE;
    }

    private void fail(Throwable err) {
        results = List.of();
        currentIndex = -1;
        error = messageOf(err);
        state = LoadState.ERROR;
        Southside.LOGGER.warn("Music request failed: {}", error);
    }

    public void playIndex(int index) {
        List<NeteaseClient.Song> songs = results;
        if (index < 0 || index >= songs.size()) return;
        currentIndex = index;
        playSong(songs.get(index));
    }

    public void playSong(NeteaseClient.Song song) {
        long request = playRequest.incrementAndGet();
        resolvingSongId = song.id();
        MusicPlayer.INSTANCE.setVolume(volume / 100f);
        client.songUrl(song.id()).whenComplete((url, err) -> {
            if (request != playRequest.get()) return;
            resolvingSongId = null;
            Southside.LOGGER.info("Music stream lookup for {}: {}", song.title(),
                    err != null ? messageOf(err) : url);
            if (err != null || url == null || url.isBlank()) {
                String reason = err == null ? "No playable audio stream"
                        : "Stream lookup failed: " + messageOf(err);
                MusicPlayer.INSTANCE.fail(song.id(), reason);
                Southside.LOGGER.warn("Music stream unavailable for {}: {}", song.title(), reason);
                return;
            }
            MusicPlayer.INSTANCE.play(song.id(), url);
        });
    }

    public boolean isLoadingSong(String songId) {
        if (songId == null) return false;
        if (songId.equals(resolvingSongId)) return true;
        MusicPlayer player = MusicPlayer.INSTANCE;
        return player.getState() == MusicPlayer.State.LOADING && songId.equals(player.getCurrentId());
    }

    public void playNext() {
        List<NeteaseClient.Song> songs = results;
        if (songs.isEmpty()) return;
        if (shuffle) {
            currentIndex = (int) (Math.random() * songs.size());
        } else {
            currentIndex = (currentIndex + 1) % songs.size();
        }
        playSong(songs.get(currentIndex));
    }

    public void playPrev() {
        List<NeteaseClient.Song> songs = results;
        if (songs.isEmpty()) return;
        currentIndex = currentIndex <= 0 ? songs.size() - 1 : currentIndex - 1;
        playSong(songs.get(currentIndex));
    }

    public void togglePause() {
        MusicPlayer.INSTANCE.togglePause();
    }

    private void onSongEnd(String songId) {
        if (loop) {
            NeteaseClient.Song current = getCurrentSong();
            if (current != null) {
                playSong(current);
                return;
            }
        }
        playNext();
    }

    public void openLogin() {
        loginState = LoginState.LOADING;
        nickname = null;
        avatarUrl = null;
        qrKey = null;
        client.qrKey().whenComplete((key, err) -> {
            if (err != null || key == null || key.isBlank()) {
                if (loginState == LoginState.LOADING) loginState = LoginState.EXPIRED;
                return;
            }
            qrKey = key;
            if (loginState == LoginState.LOADING) loginState = LoginState.WAIT_SCAN;
            startPolling();
        });
    }

    public void closeLogin() {
        loginState = LoginState.OFF;
        qrKey = null;
    }

    public void logout() {
        client.logout();
        nickname = null;
        avatarUrl = null;
        loginState = LoginState.OFF;
    }

    private void startPolling() {
        if (polling) return;
        polling = true;
        Thread thread = new Thread(() -> {
            try {
                while (polling && qrKey != null) {
                    Thread.sleep(2500);
                    String key = qrKey;
                    if (key == null) break;
                    NeteaseClient.QrCheck check = client.qrCheck(key).exceptionally(e -> null).join();
                    if (check == null) continue;
                    switch (check.code()) {
                        case 800 -> {
                            loginState = LoginState.EXPIRED;
                            return;
                        }
                        case 801 -> loginState = LoginState.WAIT_SCAN;
                        case 802 -> loginState = LoginState.WAIT_CONFIRM;
                        case 803 -> {
                            client.account().thenAccept(account -> {
                                if (account != null) {
                                    nickname = account.nickname();
                                    avatarUrl = account.avatarUrl();
                                }
                                loginState = LoginState.LOGGED_IN;
                                qrKey = null;
                            });
                            return;
                        }
                        default -> {}
                    }
                }
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            } finally {
                polling = false;
            }
        }, "Southside-MusicQR");
        thread.setDaemon(true);
        thread.start();
    }

    public void close() {
        playRequest.incrementAndGet();
        resolvingSongId = null;
        polling = false;
        qrKey = null;
        MusicPlayer.INSTANCE.stop();
        results = List.of();
        currentIndex = -1;
        state = LoadState.IDLE;
    }

    private static String messageOf(Throwable failure) {
        Throwable cause = failure.getCause() == null ? failure : failure.getCause();
        String message = cause.getMessage();
        return message == null || message.isBlank() ? cause.getClass().getSimpleName() : message;
    }
}
