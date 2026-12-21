import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import model.Address;
import readers.AddressReader;
import readers.CsvAddressReader;
import readers.XmlAddressReader;
import services.AddressStatistics;

public class AddressStatisticsTest {
    public static void main(String[] args) throws IOException {
        AddressStatistics stats = new AddressStatistics();
        for (int floor : new int[]{0, 6}) {
            try {
                stats.add(new Address("X", "Y", "1", floor));
                throw new AssertionError(floor);
            } catch (IllegalArgumentException expected) {
                assert stats.getCities().isEmpty();
            }
        }
        checkReader(new CsvAddressReader(), "city;street;house;floor\nX;Y;1;6");
        checkReader(new XmlAddressReader(), "<root><item city='X' street='Y' house='1' floor='6'/></root>");

        Address first = new Address(" A ", " B ", " 1 ", 1);
        stats.add(first);
        stats.add(new Address(new String("A"), "B", "1", 1));
        stats.add(new Address("A", "B", "2", 5));
        assert stats.getTotal() == 3;
        assert stats.getUniqueCount() == 2;
        assert stats.getDuplicates().get(first) == 2L;
        assert stats.getBuildingCount("A", 1) == 1;
        assert stats.getBuildingCount("A", 5) == 1;
    }

    private static void checkReader(AddressReader reader, String input) throws IOException {
        Path file = Files.createTempFile("address", ".txt");
        try {
            Files.writeString(file, input);
            try {
                reader.read(file, address -> { throw new AssertionError(address); });
                throw new AssertionError("Expected validation error");
            } catch (IOException e) {
                assert e.getMessage().contains("получено 6") : e;
            }
        } finally {
            Files.delete(file);
        }
    }
}
