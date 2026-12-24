import java.io.IOException;
import java.io.BufferedWriter;

final class RealEstateSystem {
    private final HouseTable houses = new HouseTable();
    private final SessionTable sessions = new SessionTable();
    private final Catalog catalog = new Catalog();
    private Output output;
    private long clock;

    void execute(String line, BufferedWriter writer) throws IOException {
        output = new Output(writer);
        CommandReader input = new CommandReader(line);
        String command = input.next();
        if (command.equals("Add")) {
            String id = input.next();
            int price = input.nextInt();
            int size = input.nextInt();
            if (houses.get(id) != null) {
                output.line("ERROR");
                return;
            }
            House house = new House(id, price, size, ++clock);
            houses.add(house);
            catalog.add(house);
            houseMessage(id, " Added Successfully");
        } else if (command.equals("Remove")) {
            House house = houses.get(input.next());
            if (house == null || !house.active) {
                output.line("ERROR");
                return;
            }
            deactivate(house);
            houseMessage(house.id, " Removed Successfully");
        } else if (command.equals("Update")) {
            House house = houses.get(input.next());
            int price = input.nextInt();
            if (house == null || !house.active || house.price == price) {
                output.line("ERROR");
                return;
            }
            catalog.remove(house);
            house.price = price;
            house.order = ++clock;
            house.version++;
            catalog.add(house);
            houseMessage(house.id, " Updated Successfully");
        } else if (command.equals("Search")) {
            String id = input.next();
            int maxPrice = input.nextInt();
            int minSize = input.nextInt();
            int count = input.nextInt();
            if (sessions.get(id) != null || count < 0 || (count > 0 && catalog.size() == 0)) {
                output.line("ERROR");
                return;
            }
            SearchSession session = new SearchSession(id, Math.min(count, catalog.size()));
            catalog.search(session, maxPrice, minSize, output);
            sessions.add(session);
        } else if (command.equals("Buy")) {
            SearchSession session = sessions.get(input.next());
            int index = input.nextInt();
            if (session == null || index < 0 || index >= session.results.length) {
                output.line("ERROR");
                return;
            }
            House house = session.results[index];
            // only the selected listing needs to match its saved version
            if (!house.active || house.version != session.versions[index]) {
                output.line("ERROR");
                return;
            }
            deactivate(house);
            houseMessage(house.id, " Sold");
        } else if (command.equals("Close")) {
            String id = input.next();
            if (!sessions.remove(id)) {
                output.line("ERROR");
                return;
            }
            output.write("Search ");
            output.write(id);
            output.line(" Closed");
        } else if (command.equals("Count")) {
            output.write("Count : ");
            output.write(catalog.size());
            output.write('\n');
        } else if (command.equals("TotalPrice")) {
            int maxPrice = input.nextInt();
            int minSize = input.nextInt();
            output.write("TotalPrice is ");
            output.write(catalog.totalPrice(maxPrice, minSize));
            output.write('\n');
        } else {
            throw new IOException("Unknown command");
        }
    }

    private void deactivate(House house) {
        catalog.remove(house);
        house.active = false;
    }

    private void houseMessage(String id, String message) throws IOException {
        output.write("House ");
        output.write(id);
        output.line(message);
    }
}
