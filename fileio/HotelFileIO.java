package hotelmanagementsystem.fileio;

import hotelmanagementsystem.entity.Hotel;

import java.io.*;

public class HotelFileIO {

    private static final String FILE_NAME =
            "hotelmanagementsystem/fileio/hotel.txt";

    private static final String TEMP_FILE =
            "hotelmanagementsystem/fileio/temp.txt";

    // Create file if not exists
    public static void createFileIfNotExists() throws IOException {

        File file = new File(FILE_NAME);

        if (!file.exists())
            file.createNewFile();
    }

    // Check duplicate Room ID
    public static boolean idExists(String id) {

        try (BufferedReader br =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = br.readLine()) != null) {

                Hotel h = Hotel.fromLine(line);

                if (h != null && h.getRoomId().equals(id))
                    return true;
            }

        } catch (IOException ignored) {
        }

        return false;
    }

    // Count records
    public static int countRecords() {

        int count = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (Hotel.fromLine(line) != null)
                    count++;
            }

        } catch (IOException ignored) {
        }

        return count;
    }

    // Add record
    public static void addHotel(Hotel h) throws IOException {

        try (PrintWriter pw = new PrintWriter(
                new BufferedWriter(
                        new FileWriter(FILE_NAME, true)))) {

            pw.println(h.toLine());
        }
    }

    // Update record
    public static boolean updateHotel(Hotel h) throws IOException {

        File inputFile = new File(FILE_NAME);
        File tempFile = new File(TEMP_FILE);

        boolean found = false;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(inputFile));

             BufferedWriter bw =
                     new BufferedWriter(new FileWriter(tempFile))) {

            String line;

            while ((line = br.readLine()) != null) {

                Hotel existing = Hotel.fromLine(line);

                if (existing != null &&
                        existing.getRoomId().equals(h.getRoomId())) {

                    bw.write(h.toLine());
                    found = true;

                } else {

                    bw.write(line);
                }

                bw.newLine();
            }
        }

        if (found) {

            if (!inputFile.delete() ||
                    !tempFile.renameTo(inputFile)) {

                throw new IOException("Update failed.");
            }

        } else {

            tempFile.delete();
        }

        return found;
    }

    // Delete record
    public static boolean deleteHotel(String id) throws IOException {

        File inputFile = new File(FILE_NAME);
        File tempFile = new File(TEMP_FILE);

        boolean found = false;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(inputFile));

             BufferedWriter bw =
                     new BufferedWriter(new FileWriter(tempFile))) {

            String line;

            while ((line = br.readLine()) != null) {

                Hotel existing = Hotel.fromLine(line);

                if (existing != null &&
                        existing.getRoomId().equals(id)) {

                    found = true;
                    continue;
                }

                bw.write(line);
                bw.newLine();
            }
        }

        if (found) {

            if (!inputFile.delete() ||
                    !tempFile.renameTo(inputFile)) {

                throw new IOException("Delete failed.");
            }

        } else {

            tempFile.delete();
        }

        return found;
    }

    // View all records
    public static Object[][] getAllHotels() {

        int total = countRecords();

        Object[][] rows = new Object[total][4];

        int idx = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = br.readLine()) != null && idx < total) {

                Hotel h = Hotel.fromLine(line);

                if (h != null) {

                    Object[] row = h.toRow();

                    rows[idx][0] = row[0];
                    rows[idx][1] = row[1];
                    rows[idx][2] = row[2];
                    rows[idx][3] = row[3];

                    idx++;
                }
            }

        } catch (IOException ignored) {
        }

        return rows;
    }

    // Search by Room ID or Guest Name
    public static Object[][] searchHotels(String keyword) {

        String kw = keyword.toLowerCase();

        int matchCount = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = br.readLine()) != null) {

                Hotel h = Hotel.fromLine(line);

                if (h != null &&
                        (h.getRoomId().toLowerCase().contains(kw)
                                || h.getGuestName().toLowerCase().contains(kw))) {

                    matchCount++;
                }
            }

        } catch (IOException ignored) {
        }

        Object[][] results = new Object[matchCount][4];

        int idx = 0;

        try (BufferedReader br =
                     new BufferedReader(new FileReader(FILE_NAME))) {

            String line;

            while ((line = br.readLine()) != null && idx < matchCount) {

                Hotel h = Hotel.fromLine(line);

                if (h != null &&
                        (h.getRoomId().toLowerCase().contains(kw)
                                || h.getGuestName().toLowerCase().contains(kw))) {

                    Object[] row = h.toRow();

                    results[idx][0] = row[0];
                    results[idx][1] = row[1];
                    results[idx][2] = row[2];
                    results[idx][3] = row[3];

                    idx++;
                }
            }

        } catch (IOException ignored) {
        }

        return results;
    }
}