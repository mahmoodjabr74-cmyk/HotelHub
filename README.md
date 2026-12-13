# HotelHub — Nablus Grand Hotel booking system

Advanced Software Engineering — Final Project, An-Najah National University
Student: **Mahmoud Jaber (12217940)** — individual project
Part D (Change Request) was cancelled by the instructor and is not included.

## Requirements

- JDK 17 or newer. No external libraries, no database, no network.

## Build and run

With Maven:

```
mvn package
java -jar target/hotelhub-1.0.jar                 # console menu
java -jar target/hotelhub-1.0.jar --acceptance    # only the Appendix A scenarios
```

Without Maven (plain `javac`):

```
build.bat   /  ./build.sh          # compile into out/
run.bat     /  ./run.sh            # console menu
run.bat --acceptance  /  ./run.sh --acceptance
```

Run from the project folder so `rooms.txt` and `hotelhub.properties` are found.

## Console menu

- **Receptionist**: register/list guests, list rooms, new booking (with extras), pay, check in,
  check out, cancel (refund), mark no-show, booking details, **Undo / Redo**, history.
- **Housekeeping**: open tasks, all tasks, mark room cleaned, room statuses.
- **Manager**: switch pricing policy (Standard / Ramadan Offer), switch payment provider,
  monthly report (console + `reports/report-YYYY-MM.txt`), audit log, set a simulated date.
- **Run acceptance scenarios**: runs all 24 scenarios of Appendix A and prints expected vs actual.

Three demo guests are registered at start-up: G-1 (REGULAR, with phone), G-2 (SILVER, no phone),
G-3 (GOLD, with phone).

## Configuration — `hotelhub.properties`

`payment.provider` (PAYFAST or GLOBALPAY), `rooms.file`, `reports.dir`, `currency` and demo SDK credentials.

## Project layout

```
src/main/java/com/thirdparty/        supplied payment SDK, copied unmodified (see payment-sdk/)
src/main/java/ps/najah/hotelhub/
  Main.java        composition root (the only place that creates concrete infrastructure)
  model/           domain: Booking, Room (+ Single/Double/Suite), Guest, Money, DateRange, Email ...
  state/           State pattern: PendingState, ConfirmedState, CheckedInState ...
  factory/         Factory Method: RoomFactory + one factory per room type, RoomLoader
  pricing/         Strategy (pricing + refund policies) and Decorator (extras)
  payment/         Adapter: PaymentGateway, PayFastAdapter, GlobalPayAdapter
  event/           Observer: BookingEventBus, BookingEvent, BookingEventListener
  notification/    e-mail / SMS observers and channels
  repository/      repository interfaces + in-memory implementations
  service/         application services, housekeeping, audit log, reports
  command/         Command pattern: commands + CommandHistory (undo/redo)
  app/             HotelSystem, AppConfig, AdjustableClock
  ui/              console menus
  acceptance/      Appendix A scenario runner
legacy-hotel/      original legacy code (Part A, not modified)
payment-sdk/       original SDK (not modified)
docs/              design document and UML (PlantUML sources + images)
```

## AI usage

AI assistance (Claude) was used while building this project. See the AI Usage Statement in the design document.
