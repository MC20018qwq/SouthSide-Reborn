package cc.polyfrost.oneconfig.gui.pages;

import cc.polyfrost.oneconfig.gui.OneConfigGui;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.asset.Image;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import cc.polyfrost.oneconfig.utils.InputHandler;
import dev.southside.music.ImageCache;
import dev.southside.music.MusicController;
import dev.southside.music.netease.NeteaseClient;
import dev.southside.music.player.MusicPlayer;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * 音乐页，布局与配色对齐 package 客户端的 MusicPlayerPage：
 * 左侧封面、进度、控制、音量与登录入口，右侧搜索框和歌曲列表。
 * package 的坐标相对整个 1280x800 窗口，这里换算成页面坐标（窗口 x+224, y+72）。
 */
public class MusicPlayerPage extends Page {
    private static final float LEFT_X = 16f;
    private static final float LEFT_W = 320f;
    private static final float RIGHT_X = 376f;
    private static final float RIGHT_W = 664f;
    private static final float TOP_Y = 32f;
    private static final float COVER = 320f;
    private static final float ROW_H = 44f;
    private static final float SEARCH_H = 40f;
    private static final float LIST_VIEW_H = 712f - (TOP_Y + SEARCH_H + 16f + 20f);

    private static final int GRAY_900 = 0xFF1A1B1E;
    private static final int GRAY_850 = 0xFF202127;
    private static final int GRAY_700 = 0xFF2B2D31;
    private static final int GRAY_500 = 0xFF333639;
    private static final int WHITE = Colors.WHITE;
    private static final int WHITE_90 = Colors.WHITE_90;
    private static final int WHITE_60 = Colors.WHITE_60;
    private static final int WHITE_50 = Colors.WHITE_50;
    private static final int WHITE_40 = 0x66FFFFFF;
    private static final int ERROR_RED = 0xFFCC4444;

    private static final SVG ICON_MUSIC = new SVG("/assets/southside/icons/music.svg");
    private static final SVG ICON_PLAY = new SVG("/assets/southside/icons/play.svg");
    private static final SVG ICON_PAUSE = new SVG("/assets/southside/icons/pause.svg");
    private static final SVG ICON_NEXT = new SVG("/assets/southside/icons/skip-next.svg");
    private static final SVG ICON_PREV = new SVG("/assets/southside/icons/skip-prev.svg");
    private static final SVG ICON_SHUFFLE = new SVG("/assets/southside/icons/shuffle.svg");
    private static final SVG ICON_REFRESH = new SVG("/assets/southside/icons/refresh.svg");
    private static final SVG ICON_VOLUME = new SVG("/assets/southside/icons/volume.svg");
    private static final SVG ICON_SEARCH = new SVG("/assets/southside/icons/search.svg");
    private static final SVG ICON_CLOSE = new SVG("/assets/southside/icons/close.svg");

    private final MusicController controller = MusicController.get();
    /** IME 目标；OneConfigGui 下提交文字走 onCharTyped，这里只负责失焦 */
    private final dev.southside.input.TextInputTarget imeTarget = new dev.southside.input.TextInputTarget() {
        @Override
        public void commitText(String value) {
            value.codePoints().forEach(MusicPlayerPage.this::onCharTyped);
        }

        @Override
        public void releaseTextInputFocus() {
            searchFocus = false;
        }
    };

    private boolean searchFocus;
    private int caret;
    private int anchor;
    private float searchTextScroll;
    private float listScroll;
    private float listScrollTarget;
    private boolean draggingSeek;
    private boolean draggingVolume;
    private float seekX;
    private float seekW;
    private float volX;
    private float volW;
    private double inputScaleX = 1.0;
    private double inputScaleY = 1.0;

    private final List<Zone> zones = new ArrayList<>();

    public MusicPlayerPage() {
        super("Music");
    }

    @Override
    public void draw(long vg, int x, int y, InputHandler inputHandler) {
        controller.ensureLoaded();
        zones.clear();
        inputScaleX = inputHandler.getXScaleFactor();
        inputScaleY = inputHandler.getYScaleFactor();

        float wheel = (float) inputHandler.getDWheel();
        if (wheel != 0f && inputHandler.mouseX() >= x + RIGHT_X - 16f) {
            listScrollTarget = clamp(listScrollTarget + wheel, listMin(), 0f);
        }
        listScroll += (listScrollTarget - listScroll) * 0.35f;
        if (Math.abs(listScrollTarget - listScroll) < 0.5f) listScroll = listScrollTarget;

        NanoVGHelper nvg = NanoVGHelper.INSTANCE;
        drawNowPlaying(vg, x, y, inputHandler, nvg);
        drawSearchAndList(vg, x, y, inputHandler, nvg);

        if (draggingSeek) applySeek(inputHandler.mouseX());
        if (draggingVolume) applyVolume(inputHandler.mouseX());
    }

    private void drawNowPlaying(long vg, int x, int y, InputHandler input, NanoVGHelper nvg) {
        float baseX = x + LEFT_X;
        float baseY = y + TOP_Y;
        NeteaseClient.Song song = controller.getCurrentSong();
        MusicPlayer player = MusicPlayer.INSTANCE;

        boolean loginView = controller.loginState == MusicController.LoginState.LOADING
                || controller.loginState == MusicController.LoginState.WAIT_SCAN
                || controller.loginState == MusicController.LoginState.WAIT_CONFIRM
                || controller.loginState == MusicController.LoginState.EXPIRED;
        if (loginView) {
            drawLoginCard(vg, baseX, baseY, input, nvg);
        } else {
            nvg.drawRoundedRect(vg, baseX, baseY, COVER, COVER, GRAY_700, 12f);
            Image cover = song == null ? null : ImageCache.cover(song.coverUrl());
            if (cover != null) {
                nvg.drawRoundImage(vg, cover, baseX, baseY, COVER, COVER, 12f);
            } else {
                nvg.drawSvg(vg, ICON_MUSIC, baseX + COVER / 2f - 18f, baseY + COVER / 2f - 18f, 36f, 36f, WHITE_40);
            }
        }

        String title = song != null ? song.title() : "Nothing playing";
        String artist = song != null ? song.artist() : "Search a song to start";
        float infoY = baseY + COVER + 34f;
        drawEllipsized(vg, title, baseX, infoY, LEFT_W, 18f, Fonts.SEMIBOLD, WHITE, nvg);
        drawEllipsized(vg, artist, baseX, infoY + 22f, LEFT_W, 13f, Fonts.WQY, WHITE_60, nvg);

        long duration = player.getDurationMs() > 0 ? player.getDurationMs()
                : (song != null ? song.durationMs() : 0L);
        long position = Math.min(player.getPositionMs(), duration > 0 ? duration : player.getPositionMs());
        float timeY = infoY + 52f;
        float barY = timeY + 12f;
        seekX = baseX;
        seekW = LEFT_W;
        nvg.drawText(vg, fmtTime(position), baseX, timeY, WHITE_50, 10f, Fonts.REGULAR);
        String total = fmtTime(duration);
        nvg.drawText(vg, total, baseX + LEFT_W - nvg.getTextWidth(vg, total, 10f, Fonts.REGULAR),
                timeY, WHITE_50, 10f, Fonts.REGULAR);

        float ratio = duration > 0 ? Math.min(1f, position / (float) duration) : 0f;
        nvg.drawRoundedRect(vg, seekX, barY, seekW, 4f, GRAY_500, 2f);
        if (ratio > 0.001f) {
            nvg.drawRoundedRect(vg, seekX, barY, Math.max(4f, seekW * ratio), 4f, Colors.PRIMARY_600, 2f);
        }
        nvg.drawCircle(vg, seekX + seekW * ratio, barY + 2f, 5f, WHITE);
        boolean seekHover = input.isAreaHovered(seekX - 4f, barY - 8f, seekW + 8f, 20f);
        zones.add(new Zone(Hit.SEEK, seekX - 4f, barY - 10f, seekW + 8f, 24f));
        if (seekHover || draggingSeek) {
            nvg.drawRoundedRect(vg, seekX, barY - 1f, seekW, 6f, withAlpha(Colors.PRIMARY_600, 0.2f), 3f);
        }

        float cy = barY + 48f;
        iconButton(vg, ICON_PREV, baseX + 8f, cy - 18f, input, WHITE_60, nvg);
        zones.add(new Zone(Hit.PREV, baseX + 8f, cy - 18f, 36f, 36f));

        float playX = baseX + 82f;
        boolean playHover = input.isAreaHovered(playX, cy - 24f, 48f, 48f);
        nvg.drawCircle(vg, playX + 24f, cy, 24f, playHover ? Colors.PRIMARY_700 : Colors.PRIMARY_600);
        boolean loading = song != null && controller.isLoadingSong(song.id());
        if (loading) {
            drawSpinner(vg, playX + 24f, cy, 9f, 2.5f, nvg);
        } else {
            boolean playing = player.getState() == MusicPlayer.State.PLAYING;
            nvg.drawSvg(vg, playing ? ICON_PAUSE : ICON_PLAY,
                    playX + 24f - 9f + (playing ? 0f : 1.5f), cy - 9f, 18f, 18f, WHITE);
        }
        zones.add(new Zone(Hit.PLAY, playX, cy - 24f, 48f, 48f));

        iconButton(vg, ICON_NEXT, baseX + 164f, cy - 18f, input, WHITE_60, nvg);
        zones.add(new Zone(Hit.NEXT, baseX + 164f, cy - 18f, 36f, 36f));

        nvg.drawSvg(vg, ICON_SHUFFLE, baseX + LEFT_W - 56f, cy - 9f, 18f, 18f,
                controller.shuffle ? Colors.PRIMARY_600 : WHITE_50);
        nvg.drawSvg(vg, ICON_REFRESH, baseX + LEFT_W - 24f, cy - 9f, 18f, 18f,
                controller.loop ? Colors.PRIMARY_600 : WHITE_50);
        zones.add(new Zone(Hit.SHUFFLE, baseX + LEFT_W - 64f, cy - 12f, 28f, 24f));
        zones.add(new Zone(Hit.LOOP, baseX + LEFT_W - 32f, cy - 12f, 28f, 24f));

        float vy = cy + 56f;
        volX = baseX + 28f;
        volW = 192f;
        nvg.drawSvg(vg, ICON_VOLUME, baseX, vy - 8f, 16f, 16f, WHITE_50);
        float volumeRatio = controller.volume / 100f;
        nvg.drawRoundedRect(vg, volX, vy - 2f, volW, 4f, GRAY_500, 2f);
        nvg.drawRoundedRect(vg, volX, vy - 2f, Math.max(4f, volW * volumeRatio), 4f, Colors.PRIMARY_600, 2f);
        nvg.drawCircle(vg, volX + volW * volumeRatio, vy, 5f, WHITE);
        zones.add(new Zone(Hit.VOLUME, volX - 6f, vy - 12f, volW + 12f, 24f));

        if (player.getState() == MusicPlayer.State.ERROR && player.getError() != null) {
            drawEllipsized(vg, "Error: " + player.getError(), baseX, vy + 24f, LEFT_W, 10f, Fonts.WQY, ERROR_RED, nvg);
        }

        float userY = vy + 46f;
        if (controller.loginState == MusicController.LoginState.LOGGED_IN) {
            nvg.drawCircle(vg, baseX + 10f, userY + 10f, 10f, GRAY_500);
            Image avatar = ImageCache.thumbnail(controller.avatarUrl);
            if (avatar != null) {
                nvg.drawRoundImage(vg, avatar, baseX, userY, 20f, 20f, 10f);
            }
            String nick = controller.nickname != null ? controller.nickname : "Signed in";
            drawEllipsized(vg, nick, baseX + 28f, userY + 14f, LEFT_W - 90f, 12f, Fonts.WQY, WHITE, nvg);
            String out = "Logout";
            float outW = nvg.getTextWidth(vg, out, 11f, Fonts.REGULAR);
            float outX = baseX + LEFT_W - outW;
            boolean outHover = input.isAreaHovered(outX - 6f, userY, outW + 6f, 20f);
            nvg.drawText(vg, out, outX, userY + 14f, outHover ? WHITE_90 : WHITE_50, 11f, Fonts.REGULAR);
            zones.add(new Zone(Hit.LOGOUT, outX - 6f, userY, outW + 6f, 20f));
        } else if (controller.loginState == MusicController.LoginState.OFF) {
            boolean hover = input.isAreaHovered(baseX, userY, LEFT_W, 20f);
            nvg.drawText(vg, "Sign in with QR to play VIP songs", baseX, userY + 14f,
                    hover ? WHITE_90 : WHITE_50, 12f, Fonts.REGULAR);
            zones.add(new Zone(Hit.LOGIN, baseX, userY, LEFT_W, 20f));
        }
    }

    private void drawLoginCard(long vg, float baseX, float baseY, InputHandler input, NanoVGHelper nvg) {
        nvg.drawRoundedRect(vg, baseX, baseY, COVER, COVER, GRAY_700, 12f);
        String title = "Scan to sign in";
        float titleW = nvg.getTextWidth(vg, title, 15f, Fonts.SEMIBOLD);
        nvg.drawText(vg, title, baseX + (COVER - titleW) / 2f, baseY + 36f, WHITE, 15f, Fonts.SEMIBOLD);

        nvg.drawSvg(vg, ICON_CLOSE, baseX + COVER - 30f, baseY + 12f, 16f, 16f, WHITE_50);
        zones.add(new Zone(Hit.QR_CLOSE, baseX + COVER - 34f, baseY + 8f, 24f, 24f));

        float size = 176f;
        float qx = baseX + (COVER - size) / 2f;
        float qy = baseY + 64f;
        nvg.drawRoundedRect(vg, qx - 4f, qy - 4f, size + 8f, size + 8f, WHITE, 8f);
        if (controller.qrKey != null) {
            Image qr = ImageCache.cover(qrUrl(controller.qrKey));
            if (qr != null) {
                nvg.drawImage(vg, qr, qx, qy, size, size);
            }
        }
        if (controller.loginState == MusicController.LoginState.LOADING) {
            drawSpinner(vg, qx + size / 2f, qy + size / 2f, 12f, 2.5f, nvg);
        }

        String status = switch (controller.loginState) {
            case LOADING -> "Loading QR code...";
            case WAIT_SCAN -> "Waiting for scan...";
            case WAIT_CONFIRM -> "Scanned - confirm on phone";
            case EXPIRED -> "QR expired - click to refresh";
            default -> "";
        };
        int color = controller.loginState == MusicController.LoginState.EXPIRED ? ERROR_RED : WHITE_60;
        float statusW = nvg.getTextWidth(vg, status, 12f, Fonts.REGULAR);
        nvg.drawText(vg, status, baseX + (COVER - statusW) / 2f, baseY + 280f, color, 12f, Fonts.REGULAR);

        if (controller.loginState == MusicController.LoginState.EXPIRED) {
            zones.add(new Zone(Hit.QR_REFRESH, qx, qy, size, size));
        }
    }

    private void drawSearchAndList(long vg, int x, int y, InputHandler input, NanoVGHelper nvg) {
        float boxX = x + RIGHT_X;
        float boxY = y + TOP_Y;
        nvg.drawRoundedRect(vg, boxX + 1f, boxY + 1f, RIGHT_W - 2f, SEARCH_H - 2f, GRAY_850, 12f);
        nvg.drawHollowRoundRect(vg, boxX, boxY, RIGHT_W, SEARCH_H,
                searchFocus ? Colors.PRIMARY_600 : GRAY_700, 12f, 1f);
        nvg.drawSvg(vg, ICON_SEARCH, boxX + 12f, boxY + 11f, 18f, 18f, WHITE_50);
        zones.add(new Zone(Hit.SEARCH, boxX, boxY, RIGHT_W, SEARCH_H));

        String text = controller.getKeywords();
        float textX = boxX + 40f;
        float textW = RIGHT_W - 120f;
        Scissor scissor = ScissorHelper.INSTANCE.scissor(vg, textX, boxY + 7f, textW, SEARCH_H - 14f);
        if (text.isEmpty()) {
            nvg.drawText(vg, "Search NetEase Cloud Music...", textX, boxY + SEARCH_H / 2f,
                    WHITE_50, 14f, Fonts.REGULAR);
            searchTextScroll = 0f;
            if (searchFocus && blinking()) {
                nvg.drawRect(vg, textX + 1f, boxY + 10f, 1f, 20f, WHITE);
            }
        } else {
            float fullW = nvg.getTextWidth(vg, text, 14f, Fonts.WQY);
            float caretX = nvg.getTextWidth(vg, text.substring(0, caret), 14f, Fonts.WQY);
            if (searchFocus) {
                float maxScroll = Math.max(0f, fullW - textW + 2f);
                if (caretX - searchTextScroll > textW - 2f) searchTextScroll = caretX - textW + 2f;
                else if (caretX - searchTextScroll < 2f) searchTextScroll = Math.max(0f, caretX - 2f);
                searchTextScroll = clamp(searchTextScroll, 0f, maxScroll);
            } else {
                searchTextScroll = 0f;
            }
            if (searchFocus && caret != anchor) {
                float start = nvg.getTextWidth(vg, text.substring(0, Math.min(caret, anchor)), 14f, Fonts.WQY);
                float end = nvg.getTextWidth(vg, text.substring(0, Math.max(caret, anchor)), 14f, Fonts.WQY);
                nvg.drawRoundedRect(vg, textX + start - searchTextScroll, boxY + 10f,
                        end - start, 20f, withAlpha(Colors.PRIMARY_600, 0.35f), 2f);
            }
            nvg.drawText(vg, text, textX - searchTextScroll, boxY + SEARCH_H / 2f, WHITE, 14f, Fonts.WQY);
            if (searchFocus && blinking()) {
                nvg.drawRect(vg, textX + caretX - searchTextScroll + 1f, boxY + 10f, 1f, 20f, WHITE);
            }
        }
        ScissorHelper.INSTANCE.resetScissor(vg, scissor);
        // 聚焦时登记为 IME 目标，候选框跟随光标；提交的文字经 OneConfigGui.onCharTyped 回到本页
        if (searchFocus) {
            float imeCaret = text.isEmpty() ? 0f
                    : nvg.getTextWidth(vg, text.substring(0, Math.min(caret, text.length())), 14f, Fonts.WQY);
            float imeX = textX + imeCaret - searchTextScroll + 1f;
            dev.southside.input.TextInputManager.INSTANCE.setNanoVgArea(imeTarget, vg,
                    imeX, boxY + 10f, imeX + 1f, boxY + 30f, false);
        } else {
            dev.southside.input.TextInputManager.INSTANCE.stopTextInput(imeTarget);
        }

        float listY = boxY + SEARCH_H + 16f;
        List<NeteaseClient.Song> results = controller.getResults();
        if (controller.getState() == MusicController.LoadState.LOADING) {
            nvg.drawText(vg, "Loading...", boxX, listY + 14f, WHITE_50, 13f, Fonts.SEMIBOLD);
        } else if (controller.getState() == MusicController.LoadState.ERROR) {
            drawEllipsized(vg, "Error: " + controller.getError(), boxX, listY + 14f, RIGHT_W,
                    13f, Fonts.WQY, ERROR_RED, nvg);
        } else if (results.isEmpty()) {
            nvg.drawText(vg, "No results found", boxX, listY + 14f, WHITE_50, 13f, Fonts.SEMIBOLD);
        }

        float rowsY = listY + 20f;
        float contentH = results.size() * ROW_H;
        listScrollTarget = clamp(listScrollTarget, Math.min(0f, LIST_VIEW_H - contentH), 0f);

        Scissor listScissor = ScissorHelper.INSTANCE.scissor(vg, boxX - 8f, rowsY - 4f, RIGHT_W + 16f, LIST_VIEW_H + 8f);
        String currentId = MusicPlayer.INSTANCE.getCurrentId();
        int first = Math.max(0, (int) Math.floor((-listScroll - ROW_H) / ROW_H) + 1);
        int end = Math.min(results.size(), (int) Math.ceil((LIST_VIEW_H + 4f - listScroll) / ROW_H));
        float rowY = rowsY + listScroll + first * ROW_H;
        for (int i = first; i < end; i++, rowY += ROW_H) {
            NeteaseClient.Song song = results.get(i);
            boolean songLoading = controller.isLoadingSong(song.id());
            boolean current = songLoading || song.id().equals(currentId);
            boolean hover = input.isAreaHovered(boxX, rowY, RIGHT_W, ROW_H - 4f);

            if (current) {
                nvg.drawRoundedRect(vg, boxX - 8f, rowY, RIGHT_W + 8f, ROW_H - 4f, GRAY_700, 8f);
                nvg.drawRoundedRect(vg, boxX - 8f, rowY + 6f, 3f, ROW_H - 16f, Colors.PRIMARY_600, 1.5f);
            } else if (hover) {
                nvg.drawRoundedRect(vg, boxX - 8f, rowY, RIGHT_W + 8f, ROW_H - 4f, GRAY_850, 8f);
            }

            float thumbY = rowY + 2f;
            nvg.drawRoundedRect(vg, boxX, thumbY, 32f, 32f, GRAY_500, 4f);
            Image thumb = ImageCache.thumbnail(song.coverUrl());
            if (thumb != null) {
                nvg.drawRoundImage(vg, thumb, boxX, thumbY, 32f, 32f, 4f);
            }

            drawEllipsized(vg, song.title(), boxX + 44f, thumbY + 12f, RIGHT_W - 140f, 13f, Fonts.WQY,
                    current ? Colors.PRIMARY_600 : WHITE_90, nvg);
            drawEllipsized(vg, song.artist(), boxX + 44f, thumbY + 28f, RIGHT_W - 140f, 11f, Fonts.WQY, WHITE_50, nvg);

            if (songLoading) {
                drawSpinner(vg, boxX + RIGHT_W - 8f, thumbY + 16f, 6f, 1.75f, nvg);
            } else {
                String dur = fmtTime(song.durationMs());
                nvg.drawText(vg, dur, boxX + RIGHT_W - nvg.getTextWidth(vg, dur, 10f, Fonts.REGULAR),
                        thumbY + 20f, WHITE_40, 10f, Fonts.REGULAR);
            }
            zones.add(new Zone(new Hit.Row(i), boxX - 8f, rowY, RIGHT_W + 8f, ROW_H - 4f));
        }
        ScissorHelper.INSTANCE.resetScissor(vg, listScissor);

        if (contentH > LIST_VIEW_H) {
            float barH = Math.max(24f, LIST_VIEW_H * (LIST_VIEW_H / contentH));
            float barY = rowsY + (-listScroll) / contentH * (LIST_VIEW_H - barH);
            nvg.drawRoundedRect(vg, boxX + RIGHT_W + 6f, barY, 4f, barH, GRAY_500, 2f);
        }
    }

    private void iconButton(long vg, SVG icon, float bx, float by, InputHandler input, int idle, NanoVGHelper nvg) {
        boolean hover = input.isAreaHovered(bx, by, 36f, 36f);
        nvg.drawSvg(vg, icon, bx + 9f, by + 9f, 18f, 18f, hover ? WHITE : idle);
    }

    private void drawEllipsized(long vg, String text, float tx, float ty, float maxW, float size,
                                cc.polyfrost.oneconfig.renderer.font.Font font, int color, NanoVGHelper nvg) {
        if (text == null || text.isEmpty()) return;
        String fitted = text;
        if (nvg.getTextWidth(vg, fitted, size, font) > maxW) {
            while (fitted.codePointCount(0, fitted.length()) > 1
                    && nvg.getTextWidth(vg, fitted + "...", size, font) > maxW) {
                fitted = fitted.substring(0, fitted.offsetByCodePoints(fitted.length(), -1));
            }
            fitted += "...";
        }
        nvg.drawText(vg, fitted, tx, ty, color, size, font);
    }

    private void drawSpinner(long vg, float cx, float cy, float radius, float stroke, NanoVGHelper nvg) {
        float start = (System.nanoTime() % 1_000_000_000L) / 1_000_000_000f * 6.2832f;
        nvg.drawArcStroke(vg, cx, cy, radius, start, start + 4.7124f, stroke);
    }

    @Override
    public void onMouseClicked(double rawX, double rawY, int button) {
        if (button != 0) return;
        // MC 传进来的是 GUI 缩放坐标，命中区是 NanoVG 坐标，按 draw 时的缩放重算
        double mouseX = cc.polyfrost.oneconfig.platform.Platform.getMousePlatform().getMouseX() / inputScaleX;
        double mouseY = cc.polyfrost.oneconfig.platform.Platform.getMousePlatform().getMouseY() / inputScaleY;
        for (int i = zones.size() - 1; i >= 0; i--) {
            Zone zone = zones.get(i);
            if (!zone.contains(mouseX, mouseY)) continue;
            if (zone.hit != Hit.SEARCH) searchFocus = false;
            switch (zone.hit) {
                case Hit.Row row -> controller.playIndex(row.index);
                case Hit.Play ignored -> controller.togglePause();
                case Hit.Next ignored -> controller.playNext();
                case Hit.Prev ignored -> controller.playPrev();
                case Hit.Shuffle ignored -> controller.shuffle = !controller.shuffle;
                case Hit.Loop ignored -> controller.loop = !controller.loop;
                case Hit.Seek ignored -> {
                    draggingSeek = true;
                    applySeek(mouseX);
                }
                case Hit.Volume ignored -> {
                    draggingVolume = true;
                    applyVolume(mouseX);
                }
                case Hit.Login ignored -> controller.openLogin();
                case Hit.QrRefresh ignored -> controller.openLogin();
                case Hit.QrClose ignored -> controller.closeLogin();
                case Hit.Logout ignored -> controller.logout();
                case Hit.Search ignored -> {
                    searchFocus = true;
                    if (OneConfigGui.INSTANCE != null) OneConfigGui.INSTANCE.allowClose = false;
                    caret = controller.getKeywords().length();
                    anchor = caret;
                }
                default -> {}
            }
            return;
        }
        unfocusSearch();
    }

    @Override
    public void onMouseReleased(double mouseX, double mouseY, int button) {
        draggingSeek = false;
        draggingVolume = false;
    }

    @Override
    public void onKeyPressed(int keyCode) {
        if (!searchFocus) return;
        String text = controller.getKeywords();
        boolean ctrl = org.lwjgl.glfw.GLFW.glfwGetKey(org.lwjgl.glfw.GLFW.glfwGetCurrentContext(),
                GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                || org.lwjgl.glfw.GLFW.glfwGetKey(org.lwjgl.glfw.GLFW.glfwGetCurrentContext(),
                GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS;
        switch (keyCode) {
            case GLFW.GLFW_KEY_ESCAPE -> unfocusSearch();
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                controller.search(text.trim());
                listScrollTarget = 0f;
                listScroll = 0f;
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (caret != anchor) deleteSelection(text);
                else if (caret > 0) replace(text, caret - 1, caret, "");
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (caret != anchor) deleteSelection(text);
                else if (caret < text.length()) replace(text, caret, caret + 1, "");
            }
            case GLFW.GLFW_KEY_LEFT -> moveCaret(ctrl ? 0 : Math.max(0, caret - 1), !shiftDown());
            case GLFW.GLFW_KEY_RIGHT -> moveCaret(ctrl ? text.length() : Math.min(text.length(), caret + 1), !shiftDown());
            case GLFW.GLFW_KEY_HOME -> moveCaret(0, !shiftDown());
            case GLFW.GLFW_KEY_END -> moveCaret(text.length(), !shiftDown());
            case GLFW.GLFW_KEY_A -> {
                if (ctrl) {
                    anchor = 0;
                    caret = text.length();
                }
            }
            case GLFW.GLFW_KEY_V -> {
                if (ctrl) insert(text, clipboard());
            }
            case GLFW.GLFW_KEY_C -> {
                if (ctrl && caret != anchor) copySelection(text);
            }
            case GLFW.GLFW_KEY_X -> {
                if (ctrl && caret != anchor) {
                    copySelection(text);
                    deleteSelection(text);
                }
            }
            default -> {}
        }
    }

    @Override
    public void onCharTyped(int codePoint) {
        if (!searchFocus || !Character.isValidCodePoint(codePoint)) return;
        if (Character.isISOControl(codePoint)) return;
        insert(controller.getKeywords(), new String(Character.toChars(codePoint)));
    }

    public boolean isTyping() {
        return searchFocus;
    }

    @Override
    public void finishUpAndClose() {
        super.finishUpAndClose();
        unfocusSearch();
        draggingSeek = false;
        draggingVolume = false;
    }

    @Override
    public boolean isBase() {
        return true;
    }

    @Override
    public int getMaxScrollHeight() {
        return 728;
    }

    private void insert(String text, String value) {
        int from = Math.min(caret, anchor);
        int to = Math.max(caret, anchor);
        replace(text, from, to, value);
    }

    private void deleteSelection(String text) {
        replace(text, Math.min(caret, anchor), Math.max(caret, anchor), "");
    }

    private void replace(String text, int from, int to, String value) {
        String next = text.substring(0, from) + value + text.substring(to);
        controller.setKeywords(next);
        caret = from + value.length();
        anchor = caret;
    }

    private void moveCaret(int index, boolean collapse) {
        caret = index;
        if (collapse) anchor = caret;
    }

    private void copySelection(String text) {
        String selected = text.substring(Math.min(caret, anchor), Math.max(caret, anchor));
        GLFW.glfwSetClipboardString(GLFW.glfwGetCurrentContext(), selected);
    }

    private String clipboard() {
        String value = GLFW.glfwGetClipboardString(GLFW.glfwGetCurrentContext());
        return value == null ? "" : value.replace("\r", "").replace("\n", "");
    }

    private void unfocusSearch() {
        if (!searchFocus) return;
        searchFocus = false;
        searchTextScroll = 0f;
        if (OneConfigGui.INSTANCE != null) OneConfigGui.INSTANCE.allowClose = true;
    }

    private void applySeek(double mouseX) {
        NeteaseClient.Song song = controller.getCurrentSong();
        long duration = MusicPlayer.INSTANCE.getDurationMs() > 0 ? MusicPlayer.INSTANCE.getDurationMs()
                : (song != null ? song.durationMs() : 0L);
        if (duration <= 0 || seekW <= 0f) return;
        float ratio = clamp((float) ((mouseX - seekX) / seekW), 0f, 1f);
        MusicPlayer.INSTANCE.seek((long) (ratio * duration));
    }

    private void applyVolume(double mouseX) {
        if (volW <= 0f) return;
        float ratio = clamp((float) ((mouseX - volX) / volW), 0f, 1f);
        controller.volume = Math.round(ratio * 100f);
        MusicPlayer.INSTANCE.setVolume(ratio);
    }

    private float listMin() {
        float content = controller.getResults().size() * ROW_H;
        return Math.min(0f, LIST_VIEW_H - content);
    }

    private static boolean blinking() {
        return (System.currentTimeMillis() / 500L) % 2 == 0;
    }

    private static boolean shiftDown() {
        long window = GLFW.glfwGetCurrentContext();
        return GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    }

    private static String qrUrl(String key) {
        return "https://api.qrserver.com/v1/create-qr-code/?size=360x360&data="
                + java.net.URLEncoder.encode("https://music.163.com/login?codekey=" + key,
                java.nio.charset.StandardCharsets.UTF_8);
    }

    private static int withAlpha(int color, float alpha) {
        int a = (int) (((color >>> 24) & 0xFF) * Math.min(1f, Math.max(0f, alpha)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String fmtTime(long ms) {
        long seconds = Math.max(0L, ms / 1000L);
        if (seconds >= 3600L) {
            return seconds / 3600L + ":" + two((seconds % 3600L) / 60L) + ":" + two(seconds % 60L);
        }
        return seconds / 60L + ":" + two(seconds % 60L);
    }

    private static String two(long value) {
        return value < 10L ? "0" + value : Long.toString(value);
    }

    private sealed interface Hit {
        Hit SEARCH = new Search();
        Hit PLAY = new Play();
        Hit NEXT = new Next();
        Hit PREV = new Prev();
        Hit SHUFFLE = new Shuffle();
        Hit LOOP = new Loop();
        Hit SEEK = new Seek();
        Hit VOLUME = new Volume();
        Hit LOGIN = new Login();
        Hit QR_REFRESH = new QrRefresh();
        Hit QR_CLOSE = new QrClose();
        Hit LOGOUT = new Logout();

        record Search() implements Hit {}
        record Row(int index) implements Hit {}
        record Play() implements Hit {}
        record Next() implements Hit {}
        record Prev() implements Hit {}
        record Shuffle() implements Hit {}
        record Loop() implements Hit {}
        record Seek() implements Hit {}
        record Volume() implements Hit {}
        record Login() implements Hit {}
        record QrRefresh() implements Hit {}
        record QrClose() implements Hit {}
        record Logout() implements Hit {}
    }

    private record Zone(Hit hit, float x, float y, float w, float h) {
        boolean contains(double mx, double my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }
}
