package test;

import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static final String[] AUDIO_FILES = {"resources/forward.wav", "resources/backward.wav"};
    private static final Random random = new Random();
    private static final int TOTAL_REPETITIONS = 20;

    public static void main(String[] args) {
        // Счётчик повторений
        AtomicInteger repetitions = new AtomicInteger(0);

        // Планировщик задач
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(() -> {
            if (repetitions.get() < TOTAL_REPETITIONS) {
                try {
                    String audioFile = AUDIO_FILES[random.nextInt(AUDIO_FILES.length)];
                    System.out.println("Команда " + (repetitions.get() + 1) + ": " + audioFile);
                    File soundFile = new File(audioFile);
                    Clip clip = AudioSystem.getClip();
                    clip.open(AudioSystem.getAudioInputStream(soundFile));
                    clip.start();
                    // Ждём окончания воспроизведения, чтобы избежать наложения
                    Thread.sleep(clip.getMicrosecondLength() / 1000);
                    repetitions.incrementAndGet();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                scheduler.shutdown();
                System.out.println("Тренировка завершена (20 повторений).");
            }
        }, 0, 1, TimeUnit.SECONDS);
    }
}