package persistence;
import java.time.LocalDateTime;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import model.*;
import java.io.*;
import java.util.*;

public class ParkingState {
    private static final String SAVE_FILE = "parking_state.json";
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    public static void save(ParkingLot lot) {
        ParkingStateData data = new ParkingStateData();
        data.floors = lot.getFloors();
        data.activeTickets = new ArrayList<>(lot.getActiveTickets().values());

        try (Writer writer = new FileWriter(SAVE_FILE)) {
            GSON.toJson(data, writer);
            System.out.println("✅ Data saved!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void loadInto(ParkingLot lot) {
        File file = new File(SAVE_FILE);
        if (!file.exists()) return;

        try (Reader reader = new FileReader(file)) {
            ParkingStateData data = GSON.fromJson(reader, ParkingStateData.class);

            lot.getFloors().clear();
            lot.getFloors().addAll(data.floors);

            lot.getActiveTickets().clear();
            for (Ticket t : data.activeTickets) {
                lot.getActiveTickets().put(t.getTicketId(), t);

                // Re-park vehicle
                for (ParkingFloor f : lot.getFloors()) {
                    if (f.getFloorNumber() == t.getFloorNumber()) {
                        for (ParkingSlot s : f.getSlots()) {
                            if (s.getSlotNumber() == t.getSlotNumber()) {
                                s.parkVehicle(t.getVehicle());
                                break;
                            }
                        }
                        break;
                    }
                }
            }
            System.out.println("✅ " + data.activeTickets.size() + " vehicles restored from JSON!");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static class ParkingStateData {
        List<ParkingFloor> floors = new ArrayList<>();
        List<Ticket> activeTickets = new ArrayList<>();
    }
}