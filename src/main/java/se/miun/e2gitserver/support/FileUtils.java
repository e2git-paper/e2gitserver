package se.miun.e2gitserver.support;

import se.miun.e2gitserver.logger.E2GitLogger;

import java.io.File;
import java.io.IOException;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.logging.Logger;

public final class FileUtils {

    private static FileUtils INSTANCE;
    private Logger LOGGER = E2GitLogger.getLogger(this.getClass());

    private FileUtils() { }

    public static FileUtils getInstance() {
        if (INSTANCE == null) {
            synchronized (FileUtils.class) {
                if (INSTANCE == null) {
                    INSTANCE = new FileUtils();
                }
            }
        }
        return INSTANCE;
    }

    public Map<String, String> reassembleChunks(final String numChunksString,
                                                final Path outputDir,
                                                final Path inputDir,
                                                final String encFileName) {
        Map<String, String> result = new HashMap<>();
        int numChunks = Integer.parseInt(numChunksString);
        Path outputFilePath = outputDir.resolve(encFileName);

        try {
            Files.createDirectories(outputDir);
        } catch (IOException e) {
            e.printStackTrace();
            result.put(AppConfig.ERROR_KEY, "Failed to create directories");
            return result;
        }

        List<File> sortedChunks = getAbsolutePaths(inputDir.toString()).stream()
            .map(File::new)
            .sorted(Comparator.comparingInt(this::extractPartNumber))
            .collect(Collectors.toList());

        if (numChunks != sortedChunks.size()) {
            result.put(AppConfig.ERROR_KEY, numChunks + getCommaSeparatedPartNumbers(inputDir.toString()));
            return result;
        }

        try (FileOutputStream fos = new FileOutputStream(outputFilePath.toFile())) {
            byte[] buffer = new byte[1024];
            for (File chunk : sortedChunks) {
                try (FileInputStream fis = new FileInputStream(chunk)) {
                    int bytesRead;
                    while ((bytesRead = fis.read(buffer)) != -1) {
                        fos.write(buffer, 0, bytesRead);
                    }
                }
            }
            result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
        } catch (IOException e) {
            e.printStackTrace();
            result.put(AppConfig.ERROR_KEY, AppConfig.NONE);
        }

        return result;
    }

    public Map<String, String> deleteAndOverwriteFile(final Path filePath) throws IOException {
        Map<String, String> result = new HashMap<>();
        File fileFile = new File(filePath.toString());
        if (!fileFile.exists()) {
            throw new IOException("File does not exist");
        }

        long length = fileFile.length();
        if (length > 0) {
            long bytesToOverwrite = Math.min(length, AppConfig.OVERWRITE_LIMIT);
            try (FileOutputStream fos = new FileOutputStream(fileFile)) {
                byte[] zeroBytes = new byte[1024];
                long totalWritten = 0;
                while (totalWritten < bytesToOverwrite) {
                    long remaining = bytesToOverwrite - totalWritten;
                    int bytesToWrite = (int) Math.min(remaining, zeroBytes.length);
                    fos.write(zeroBytes, 0, bytesToWrite);
                    totalWritten += bytesToWrite;
                }
                fos.flush();
            }
        }

        Path fileToDeletePath = fileFile.toPath();
        Path tmpPath = Files.createTempFile(fileToDeletePath.getParent(), "zero_fill_temp", ".tmp");
        Files.move(fileToDeletePath, tmpPath, StandardCopyOption.REPLACE_EXISTING);

        Files.delete(tmpPath);

        return result;
    }

    public Map<String, String> moveFileToNewDir(final String encFileName,
                                                final Path destinationDir,
                                                final boolean chunk) {
        Map<String, String> result = new HashMap<>();
        try {
            Path tmpDir = Paths.get(System.getProperty(AppConfig.JAVA_TMP));
            Path sourceFile = tmpDir.resolve(encFileName);
            Path destinationFile = destinationDir.resolve(encFileName);

            if (Files.notExists(destinationDir)) {
                Files.createDirectories(destinationDir);
            }

            Files.move(sourceFile, destinationFile, StandardCopyOption.REPLACE_EXISTING);

            if (Files.exists(destinationFile)) {
                if (Files.notExists(sourceFile) && chunk) {
                    result.put(AppConfig.COMMAND_SUCCESS, AppConfig.NONE);
                } else {
                    result.put(AppConfig.COMMAND_KEY, AppConfig.COMMAND_RESEND_LAST_PACKAGE);
                }
            } else {
                result.put(AppConfig.COMMAND_KEY, AppConfig.COMMAND_RESEND_LAST_PACKAGE);
            }

        } catch (IOException e) {
            result.put(AppConfig.COMMAND_KEY, AppConfig.COMMAND_RESEND_LAST_PACKAGE);
        }
        return result;
    }

    public void deleteDirectoryAndContents(final Path directoryPath) {
        try {
            if (Files.exists(directoryPath)) {
                Files.walk(directoryPath)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException e) {
                                e.printStackTrace();
                            }
                        });
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public String getFileSize(final Path filePath) {
        try {
            return Long.toString(Files.size(filePath));
        } catch (IOException e) {
            return Integer.toString(0);
        }
    }

    public boolean checkIfFileExists(final Path path) {
        return new File(path.toString()).exists();
    }

    public void saveStringToFile(final String content) {
        Path path = Paths.get(System.getProperty(AppConfig.JAVA_TMP), content);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            Files.write(path, content.getBytes());
        } catch (IOException e) {
            LOGGER.warning(e.getMessage());
        }
    }

    public void saveStringToFile(final String content, final String fileName) {
        Path path = Paths.get(System.getProperty(AppConfig.JAVA_TMP), fileName);
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }

            Files.write(path, content.getBytes());
        } catch (IOException e) {
            LOGGER.error(e.getMessage());
        } catch (NullPointerException e) {
            LOGGER.error(e.getMessage());
        }
    }

    public List<String> getAbsolutePaths(final String directoryPath) {
        File directory = new File(directoryPath);

        if (!directory.exists() || !directory.isDirectory()) {
            LOGGER.error("The provided path is not a directory or does not exist.");
            return Collections.emptyList();
        }

        return Arrays.stream(directory.listFiles())
            .filter(File::isFile)
            .map(File::getAbsolutePath)
            .collect(Collectors.toList());
    }

    private int extractPartNumber(final File file) {
        try {
            return Arrays.stream(file.getName().split("\\."))
                .reduce((first, second) -> second)
                .map(part -> part.replaceAll("\\D", ""))
                .filter(part -> !part.isEmpty())
                .map(Integer::parseInt)
                .orElse(Integer.MAX_VALUE);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return Integer.MAX_VALUE;
        }
    }

    private String getCommaSeparatedPartNumbers(final String directoryPath) {
        try (Stream<Path> filePathStream = Files.list(Path.of(directoryPath))) {
            return filePathStream
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .map(this::extractPartNumber)
                .map(String::valueOf)
                .collect(Collectors.joining(" "));
        } catch (IOException e) {
            e.printStackTrace();
            return AppConfig.NONE;
        }
    }
}
