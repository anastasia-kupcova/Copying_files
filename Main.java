import java.io.*;
public class Main {
    public static void main(String[] args) {
        try {
            System.out.println("=== Подготовка файлов ===\n");
            createTestFiles();
            // Определяем пути для копирования
            String source1 = "test_file1.txt";
            String source2 = "test_file2.txt";
            String dest1_seq = "sequential_copy/file1_copy.txt";
            String dest2_seq = "sequential_copy/file2_copy.txt";
            String dest1_par = "parallel_copy/file1_copy.txt";
            String dest2_par = "parallel_copy/file2_copy.txt";
            System.out.println("\n=== ЗАПУСК КОПИРОВАНИЯ ===\n");
            // Последовательное копирование
            sequentialCopy(source1, dest1_seq, source2, dest2_seq);
            // Параллельное копирование
            parallelCopy(source1, dest1_par, source2, dest2_par);
        } catch (IOException e) {
            System.out.println("Ошибка при создании тестовых файлов: " + e.getMessage());
        }
    }
    // Метод для копирования файла с использованием потоков
    public static void copyFileWithStreams(String sourcePath, String destPath) throws IOException {
        File sourceFile = new File(sourcePath);
        File destFile = new File(destPath);
        // Создаем директорию назначения, если её нет
        destFile.getParentFile().mkdirs();
        try (FileInputStream fis = new FileInputStream(sourceFile);
             FileOutputStream fos = new FileOutputStream(destFile)) {
            byte[] buffer = new byte[1024]; // Буфер 1KB
            int length;
            // Читаем из входного потока и пишем в выходной
            while ((length = fis.read(buffer)) > 0) {
                fos.write(buffer, 0, length);
            }
        }
        System.out.println("Скопирован: " + sourceFile.getName() + " → " + destFile.getName());
    }
    // Последовательное копирование двух файлов
    public static void sequentialCopy(String source1, String dest1, String source2, String dest2) {
        System.out.println("=== Последовательное копирование ===");
        long startTime = System.currentTimeMillis();
        try {
            // Копируем первый файл
            copyFileWithStreams(source1, dest1);
            // Копируем второй файл
            copyFileWithStreams(source2, dest2);
        } catch (IOException e) {
            System.out.println("Ошибка при копировании: " + e.getMessage());
        }
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        System.out.println("Время последовательного копирования: " + duration + " мс\n");
    }
    // Параллельное копирование двух файлов с использованием Thread
    public static void parallelCopy(String source1, String dest1, String source2, String dest2) {
        System.out.println("=== Параллельное копирование ===");
        long startTime = System.currentTimeMillis();
        // Создаем первый поток для копирования файла 1
        Thread thread1 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    copyFileWithStreams(source1, dest1);
                } catch (IOException e) {
                    System.out.println("Ошибка при копировании первого файла: " + e.getMessage());
                }
            }
        });
        // Создаем второй поток для копирования файла 2
        Thread thread2 = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    copyFileWithStreams(source2, dest2);
                } catch (IOException e) {
                    System.out.println("Ошибка при копировании второго файла: " + e.getMessage());
                }
            }
        });
        // Запускаем оба потока
        thread1.start();
        thread2.start();
        // Ждем завершения обоих потоков
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            System.out.println("Ожидание потоков было прервано");
        }
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        System.out.println("Время параллельного копирования: " + duration + " мс\n");
    }
    // Создание тестовых файлов
    public static void createTestFiles() throws IOException {
        String[] files = {"test_file1.txt", "test_file2.txt"};
        for (String fileName : files) {
            try (PrintWriter writer = new PrintWriter(fileName)) {
                writer.println("Тестовый файл: " + fileName);
                // Заполняем файл данными
                for (int i = 0; i < 1000; i++) {
                    writer.println("Строка " + i + ": Данные для файла " + fileName);
                }
            }
            System.out.println("Создан тестовый файл: " + fileName);
        }
    }
}