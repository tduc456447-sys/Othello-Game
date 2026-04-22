package Managers;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.net.URL;

public class SoundManager {

    private Clip clip;
    private String currentPath;
    private int currentVolume = 50;
    private long pausePosition = 0;
    private boolean paused = false;

    public synchronized void play(String path) {
        if (path == null || path.isBlank()) {
            System.out.println("⚠ Đường dẫn âm thanh không hợp lệ.");
            return;
        }

        // Nếu đang phát đúng bài này rồi thì không mở lại clip
        if (clip != null && path.equals(currentPath) && clip.isOpen()) {
            if (paused) {
                resume();
            }
            return;
        }

        stopAndCloseCurrentClip();

        try {
            URL url = getClass().getResource(path);
            if (url == null) {
                System.out.println("❌ Không tìm thấy file âm thanh: " + path);
                return;
            }

            AudioInputStream audioStream =
                    AudioSystem.getAudioInputStream(new BufferedInputStream(url.openStream()));

            Clip newClip = AudioSystem.getClip();
            newClip.open(audioStream);

            // Clip đã nạp xong dữ liệu, có thể đóng stream để tránh giữ tài nguyên
            audioStream.close();

            clip = newClip;
            currentPath = path;
            pausePosition = 0;
            paused = false;

            applyVolumeToCurrentClip();
            clip.setFramePosition(0);
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();

        } catch (UnsupportedAudioFileException e) {
            System.out.println("❌ File âm thanh không được hỗ trợ: " + path);
            e.printStackTrace();
        } catch (LineUnavailableException e) {
            System.out.println("❌ Không mở được thiết bị âm thanh.");
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("❌ Lỗi đọc file âm thanh: " + path);
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("❌ Lỗi không xác định khi phát âm thanh.");
            e.printStackTrace();
        }
    }

    public synchronized void pause() {
        if (clip != null && clip.isOpen() && clip.isRunning()) {
            pausePosition = clip.getMicrosecondPosition();
            clip.stop();
            paused = true;
        }
    }

    public synchronized void resume() {
        if (clip != null && clip.isOpen() && paused) {
            long length = clip.getMicrosecondLength();

            if (pausePosition < 0 || pausePosition > length) {
                pausePosition = 0;
            }

            clip.setMicrosecondPosition(pausePosition);
            clip.start();
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            paused = false;
        }
    }

    public synchronized void stop() {
        if (clip != null && clip.isOpen()) {
            clip.stop();
            clip.setFramePosition(0);
        }
        pausePosition = 0;
        paused = false;
    }

    public synchronized void close() {
        stopAndCloseCurrentClip();
    }

    public synchronized boolean isPlaying() {
        return clip != null && clip.isOpen() && clip.isRunning();
    }

    public synchronized boolean isPaused() {
        return clip != null && clip.isOpen() && paused;
    }

    public synchronized void setVolume(int value) {
        currentVolume = Math.max(0, Math.min(100, value));
        applyVolumeToCurrentClip();
    }

    public synchronized int getVolume() {
        return currentVolume;
    }

    public synchronized String getCurrentPath() {
        return currentPath;
    }

    private void applyVolumeToCurrentClip() {
        if (clip == null || !clip.isOpen()) {
            return;
        }

        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }

        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float min = gain.getMinimum();
        float max = gain.getMaximum();

        float dB;
        if (currentVolume <= 0) {
            dB = min;
        } else {
            // scale mượt hơn cho tai người nghe
            float normalized = currentVolume / 100.0f;
            dB = (float) (20.0 * Math.log10(normalized));

            if (dB < min) dB = min;
            if (dB > max) dB = max;
        }

        gain.setValue(dB);
    }

    private void stopAndCloseCurrentClip() {
        if (clip != null) {
            try {
                clip.stop();
            } catch (Exception ignored) {
            }

            try {
                clip.flush();
            } catch (Exception ignored) {
            }

            try {
                clip.close();
            } catch (Exception ignored) {
            }
        }

        clip = null;
        currentPath = null;
        pausePosition = 0;
        paused = false;
    }
}