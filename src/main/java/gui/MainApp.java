package gui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.*;
import persistence.ParkingState;
import utils.PdfGenerator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class MainApp extends Application {
    private ParkingLot parkingLot;
    private StackPane contentArea;
    private Stage primaryStage;
    private BorderPane root;
    private VBox sidebar;
    private HBox mobileNav;
    private Button[] navButtonsDesktop;
    private Button[] navButtonsMobile;

    private static final double MOBILE_BREAKPOINT = 650;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        parkingLot = new ParkingLot("Aditya Parking Hub - Mumbai");
        initializeParkingLot();
        ParkingState.loadInto(parkingLot);   // JSON restore

        stage.setTitle("Aditya Parking Hub - Dashboard");

        root = new BorderPane();
        root.getStyleClass().add("root");

        // --- Desktop Sidebar ---
        sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);

        Label titleLabel = new Label("Aditya Parking\nHub");
        titleLabel.getStyleClass().add("sidebar-title");

        Button navDashboardD = new Button("📊 Dashboard");
        Button navParkD = new Button("🚘 Park Vehicle");
        Button navExitD = new Button("🚪 Exit & Pay");

        navButtonsDesktop = new Button[]{navDashboardD, navParkD, navExitD};
        for (Button btn : navButtonsDesktop) {
            btn.getStyleClass().add("nav-button");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setOnAction(e -> {
                setActiveNav(navButtonsDesktop, btn);
                setActiveNavMobileFromDesktop(btn);
                if (btn == navDashboardD) showDashboard();
                else if (btn == navParkD) showParkVehicle();
                else if (btn == navExitD) showExitVehicle();
            });
        }
        navDashboardD.getStyleClass().add("nav-button-active");
        sidebar.getChildren().addAll(titleLabel, navDashboardD, navParkD, navExitD);

        // --- Mobile Bottom Nav ---
        mobileNav = new HBox(5);
        mobileNav.getStyleClass().add("mobile-nav");
        mobileNav.setAlignment(Pos.CENTER);

        Button navDashboardM = new Button("📊 Dashboard");
        Button navParkM = new Button("🚘 Park");
        Button navExitM = new Button("🚪 Exit");

        navButtonsMobile = new Button[]{navDashboardM, navParkM, navExitM};
        for (Button btn : navButtonsMobile) {
            btn.getStyleClass().add("mobile-nav-button");
            HBox.setHgrow(btn, Priority.ALWAYS);
            btn.setMaxWidth(Double.MAX_VALUE);
            
            btn.setOnAction(e -> {
                setActiveNavMobile(navButtonsMobile, btn);
                setActiveNavDesktopFromMobile(btn);
                if (btn == navDashboardM) showDashboard();
                else if (btn == navParkM) showParkVehicle();
                else if (btn == navExitM) showExitVehicle();
            });
        }
        navDashboardM.getStyleClass().add("mobile-nav-button-active");
        mobileNav.getChildren().addAll(navDashboardM, navParkM, navExitM);

        // --- Content Area ---
        contentArea = new StackPane();
        contentArea.getStyleClass().add("main-content");
        root.setCenter(contentArea);

        // Initial View
        showDashboard();

        Scene scene = new Scene(root, 1000, 700);
        try {
            String cssPath = Objects.requireNonNull(getClass().getResource("/css/style.css")).toExternalForm();
            scene.getStylesheets().add(cssPath);
        } catch (Exception e) {
            System.out.println("CSS file not found: " + e.getMessage());
        }

        // Responsive Layout Listener
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            updateLayoutForWidth(newVal.doubleValue());
        });

        // Trigger initial layout
        updateLayoutForWidth(1000);

        stage.setScene(scene);
        stage.setOnCloseRequest(e -> ParkingState.save(parkingLot));
        stage.show();
    }

    private void updateLayoutForWidth(double width) {
        if (width < MOBILE_BREAKPOINT) {
            // Mobile Mode: Remove left sidebar, add bottom nav
            root.setLeft(null);
            root.setBottom(mobileNav);
        } else {
            // Desktop Mode: Remove bottom nav, add left sidebar
            root.setBottom(null);
            root.setLeft(sidebar);
        }
    }

    private void setActiveNavMobileFromDesktop(Button desktopBtn) {
        if (desktopBtn == navButtonsDesktop[0]) setActiveNavMobile(navButtonsMobile, navButtonsMobile[0]);
        else if (desktopBtn == navButtonsDesktop[1]) setActiveNavMobile(navButtonsMobile, navButtonsMobile[1]);
        else if (desktopBtn == navButtonsDesktop[2]) setActiveNavMobile(navButtonsMobile, navButtonsMobile[2]);
    }

    private void setActiveNavDesktopFromMobile(Button mobileBtn) {
        if (mobileBtn == navButtonsMobile[0]) setActiveNav(navButtonsDesktop, navButtonsDesktop[0]);
        else if (mobileBtn == navButtonsMobile[1]) setActiveNav(navButtonsDesktop, navButtonsDesktop[1]);
        else if (mobileBtn == navButtonsMobile[2]) setActiveNav(navButtonsDesktop, navButtonsDesktop[2]);
    }

    private void setActiveNavMobile(Button[] all, Button active) {
        for (Button b : all) {
            b.getStyleClass().remove("mobile-nav-button-active");
            if (!b.getStyleClass().contains("mobile-nav-button")) {
                b.getStyleClass().add("mobile-nav-button");
            }
        }
        active.getStyleClass().add("mobile-nav-button-active");
    }

    private void setActiveNav(Button[] all, Button active) {
        for (Button b : all) {
            b.getStyleClass().remove("nav-button-active");
            if (!b.getStyleClass().contains("nav-button")) {
                b.getStyleClass().add("nav-button");
            }
        }
        active.getStyleClass().add("nav-button-active");
    }

    // ==========================================
    // VIEW: Dashboard
    // ==========================================
    private void showDashboard() {
        VBox dashboard = new VBox(30);
        dashboard.setPadding(new Insets(20));

        Label header = new Label("Dashboard Overview");
        header.getStyleClass().add("header-title");
        Label subHeader = new Label("Real-time parking statistics for Aditya Parking Hub - Mumbai");
        subHeader.getStyleClass().add("header-subtitle");
        
        VBox headerBox = new VBox(5, header, subHeader);

        // Top Cards Wrap Layout for Mobile Responsiveness
        FlowPane cardsBox = new FlowPane(20, 20);
        cardsBox.setAlignment(Pos.CENTER_LEFT);
        
        int totalSlots = 4 * 30;
        int activeVehicles = parkingLot.getActiveTickets().size();
        int freeSlots = totalSlots - activeVehicles;

        cardsBox.getChildren().addAll(
            createStatCard("Total Slots", String.valueOf(totalSlots)),
            createStatCard("Parked Vehicles", String.valueOf(activeVehicles)),
            createStatCard("Available Slots", String.valueOf(freeSlots))
        );

        // Floors Status
        Label floorsHeader = new Label("Floors Status");
        floorsHeader.getStyleClass().add("header-title");
        floorsHeader.setStyle("-fx-font-size: 24px; -fx-padding: 20 0 10 0;");

        FlowPane floorsPane = new FlowPane(15, 15);
        for (ParkingFloor f : parkingLot.getFloors()) {
            long free = f.getSlots().stream().filter(s -> !s.isOccupied()).count();
            
            VBox floorCard = new VBox(10);
            floorCard.getStyleClass().add("floor-card");
            
            Label fTitle = new Label("Floor " + f.getFloorNumber());
            fTitle.getStyleClass().add("floor-title");
            
            Label fStats = new Label(free + " / 30 Free");
            if (free > 5) {
                fStats.getStyleClass().add("floor-free");
            } else if (free > 0) {
                fStats.setStyle("-fx-text-fill: #FFB300; -fx-font-weight: bold; -fx-font-size: 18px;"); // Warning Yellow
            } else {
                fStats.getStyleClass().add("floor-full");
                fStats.setText("FULL");
            }

            floorCard.getChildren().addAll(fTitle, fStats);
            floorsPane.getChildren().add(floorCard);
        }

        dashboard.getChildren().addAll(headerBox, cardsBox, floorsHeader, floorsPane);
        
        contentArea.getChildren().clear();
        contentArea.getChildren().add(dashboard);
    }

    private VBox createStatCard(String title, String value) {
        VBox card = new VBox(10);
        card.getStyleClass().add("dashboard-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        
        Label tLabel = new Label(title);
        tLabel.getStyleClass().add("card-title");
        
        Label vLabel = new Label(value);
        vLabel.getStyleClass().add("card-value");
        
        card.getChildren().addAll(tLabel, vLabel);
        return card;
    }

    // ==========================================
    // VIEW: Park Vehicle
    // ==========================================
    private void showParkVehicle() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));

        Label header = new Label("Park New Vehicle");
        header.getStyleClass().add("header-title");
        Label subHeader = new Label("Enter vehicle details to assign a parking slot.");
        subHeader.getStyleClass().add("header-subtitle");
        VBox headerBox = new VBox(5, header, subHeader);

        // Form
        VBox form = new VBox(20);
        form.getStyleClass().add("form-container");

        Label formTitle = new Label("Vehicle Registration");
        formTitle.getStyleClass().add("form-title");

        Label typeLabel = new Label("Vehicle Type");
        typeLabel.getStyleClass().add("form-label");
        ComboBox<VehicleType> typeCombo = new ComboBox<>();
        typeCombo.getItems().addAll(VehicleType.values());
        typeCombo.setValue(VehicleType.CAR);
        typeCombo.setMaxWidth(Double.MAX_VALUE);
        typeCombo.getStyleClass().add("combo-box");

        Label regLabel = new Label("Registration Number");
        regLabel.getStyleClass().add("form-label");
        TextField regField = new TextField();
        regField.setPromptText("e.g. MH01AB1234");
        regField.getStyleClass().add("text-field");

        Button parkBtn = new Button("Assign Parking Slot");
        parkBtn.getStyleClass().add("primary-button");

        parkBtn.setOnAction(e -> {
            String regNo = regField.getText().trim().toUpperCase();
            if (regNo.isEmpty()) {
                showAlert("Error", "Registration number cannot be empty.");
                return;
            }
            Vehicle v = new Vehicle(typeCombo.getValue(), regNo);
            Ticket t = parkingLot.parkVehicle(v);
            if (t != null) {
                showAlert("Success", "Vehicle Parked!\n\nDetails:\n" + t.toString());
                ParkingState.save(parkingLot);
                regField.clear();
            } else {
                showAlert("Full!", "No available slots for " + typeCombo.getValue() + ".");
            }
        });

        form.getChildren().addAll(formTitle, typeLabel, typeCombo, regLabel, regField, parkBtn);

        container.getChildren().addAll(headerBox, form);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(container);
    }

    // ==========================================
    // VIEW: Exit Vehicle
    // ==========================================
    private void showExitVehicle() {
        VBox container = new VBox(20);
        container.setPadding(new Insets(20));

        Label header = new Label("Vehicle Exit & Payment");
        header.getStyleClass().add("header-title");
        Label subHeader = new Label("Process exiting vehicles and generate parking bill.");
        subHeader.getStyleClass().add("header-subtitle");
        VBox headerBox = new VBox(5, header, subHeader);

        // Form
        VBox form = new VBox(20);
        form.getStyleClass().add("form-container");

        Label formTitle = new Label("Check Ticket");
        formTitle.getStyleClass().add("form-title");

        Label ticketLabel = new Label("Ticket ID");
        ticketLabel.getStyleClass().add("form-label");
        TextField ticketField = new TextField();
        ticketField.setPromptText("Paste Ticket ID here");
        ticketField.getStyleClass().add("text-field");

        Button exitBtn = new Button("Process Payment & Exit");
        exitBtn.getStyleClass().add("danger-button");

        exitBtn.setOnAction(e -> {
            String tid = ticketField.getText().trim();
            if (tid.isEmpty()) {
                showAlert("Error", "Ticket ID cannot be empty.");
                return;
            }

            Ticket ticket = parkingLot.getTicket(tid);
            if (ticket == null) {
                showAlert("Error", "Invalid or unknown Ticket ID.");
                return;
            }

            double fee = parkingLot.exitVehicle(tid);
            String exitTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy hh:mm:ss a"));
            String pdfName = PdfGenerator.generateBill(ticket, fee, exitTime);

            showAlert("Bill Generated", "Vehicle Exited Successfully.\nAmount Due: \u20B9" + fee + "\n\nPDF saved as: " + pdfName);
            ParkingState.save(parkingLot);
            ticketField.clear();
        });

        form.getChildren().addAll(formTitle, ticketLabel, ticketField, exitBtn);

        container.getChildren().addAll(headerBox, form);

        contentArea.getChildren().clear();
        contentArea.getChildren().add(container);
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.initOwner(primaryStage);
        alert.showAndWait();
    }

    private void initializeParkingLot() {
        for (int f = 1; f <= 4; f++) {
            ParkingFloor floor = new ParkingFloor(f);
            for (int s = 1; s <= 30; s++) {
                // 10 small, 12 medium, 8 large slots
                SlotType type = (s <= 10) ? SlotType.SMALL : (s <= 22) ? SlotType.MEDIUM : SlotType.LARGE;
                floor.addSlot(new ParkingSlot(s, type));
            }
            parkingLot.addFloor(floor);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}