package ps.najah.hotelhub;

import com.thirdparty.GlobalPayGateway;
import com.thirdparty.PayFastClient;
import ps.najah.hotelhub.acceptance.AcceptanceRunner;
import ps.najah.hotelhub.app.AdjustableClock;
import ps.najah.hotelhub.app.AppConfig;
import ps.najah.hotelhub.app.HotelSystem;
import ps.najah.hotelhub.app.HotelSystemFactory;
import ps.najah.hotelhub.command.CommandHistory;
import ps.najah.hotelhub.event.BookingEventBus;
import ps.najah.hotelhub.event.BookingEventType;
import ps.najah.hotelhub.factory.DoubleRoomFactory;
import ps.najah.hotelhub.factory.RoomLoader;
import ps.najah.hotelhub.factory.SingleRoomFactory;
import ps.najah.hotelhub.factory.SuiteRoomFactory;
import ps.najah.hotelhub.model.MembershipLevel;
import ps.najah.hotelhub.notification.ConsoleEmailSender;
import ps.najah.hotelhub.notification.ConsoleSmsSender;
import ps.najah.hotelhub.notification.EmailNotifier;
import ps.najah.hotelhub.notification.SmsNotifier;
import ps.najah.hotelhub.payment.GlobalPayAdapter;
import ps.najah.hotelhub.payment.PayFastAdapter;
import ps.najah.hotelhub.payment.PaymentGatewayRegistry;
import ps.najah.hotelhub.pricing.ActivePricingPolicy;
import ps.najah.hotelhub.pricing.ExtrasDecoratorChain;
import ps.najah.hotelhub.pricing.FullRefundPolicy;
import ps.najah.hotelhub.pricing.LongStayAdjustment;
import ps.najah.hotelhub.pricing.MembershipAdjustment;
import ps.najah.hotelhub.pricing.NoticePeriodRefundPolicy;
import ps.najah.hotelhub.pricing.PricingService;
import ps.najah.hotelhub.pricing.RamadanOfferPolicy;
import ps.najah.hotelhub.pricing.RefundPolicySelector;
import ps.najah.hotelhub.pricing.StandardPricingPolicy;
import ps.najah.hotelhub.pricing.SummerSeasonAdjustment;
import ps.najah.hotelhub.repository.BookingRepository;
import ps.najah.hotelhub.repository.InMemoryAuditLogRepository;
import ps.najah.hotelhub.repository.InMemoryBookingRepository;
import ps.najah.hotelhub.repository.InMemoryGuestRepository;
import ps.najah.hotelhub.repository.InMemoryHousekeepingTaskRepository;
import ps.najah.hotelhub.repository.InMemoryRoomRepository;
import ps.najah.hotelhub.repository.RoomRepository;
import ps.najah.hotelhub.service.AuditLog;
import ps.najah.hotelhub.service.AuditLogListener;
import ps.najah.hotelhub.service.BookingService;
import ps.najah.hotelhub.service.CancellationService;
import ps.najah.hotelhub.service.ConsoleReportPrinter;
import ps.najah.hotelhub.service.GuestService;
import ps.najah.hotelhub.service.HousekeepingListener;
import ps.najah.hotelhub.service.HousekeepingService;
import ps.najah.hotelhub.service.PaymentService;
import ps.najah.hotelhub.service.ReportService;
import ps.najah.hotelhub.service.RoomService;
import ps.najah.hotelhub.service.StayService;
import ps.najah.hotelhub.service.TextFileReportExporter;
import ps.najah.hotelhub.ui.ConsoleIO;
import ps.najah.hotelhub.ui.MainMenu;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Composition root: the only place that creates concrete infrastructure (repositories, SDK clients,
 * adapters, senders, exporters, strategies) and wires them into the services through constructors.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        AppConfig config = AppConfig.load(Path.of("hotelhub.properties"));
        HotelSystemFactory scenarioFactory = (clock, provider) ->
                assemble(config.withPaymentProvider(provider), clock, new PrintStream(OutputStream.nullOutputStream()));
        AcceptanceRunner acceptance = new AcceptanceRunner(scenarioFactory, System.out);

        if (List.of(args).contains("--acceptance")) {
            System.exit(acceptance.run() ? 0 : 1);
        }

        HotelSystem system = assemble(config, AdjustableClock.systemDefault(), System.out);
        seedDemoGuests(system);
        new MainMenu(new ConsoleIO(System.in, System.out), system, acceptance).start();
    }

    public static HotelSystem assemble(AppConfig config, AdjustableClock clock, PrintStream out) {
        // repositories
        RoomRepository roomRepository = new InMemoryRoomRepository();
        BookingRepository bookingRepository = new InMemoryBookingRepository();
        new RoomLoader(List.of(new SingleRoomFactory(), new DoubleRoomFactory(), new SuiteRoomFactory()))
                .load(config.roomsFile())
                .forEach(roomRepository::save);
        AuditLog auditLog = new AuditLog(new InMemoryAuditLogRepository(), clock);

        // observer wiring
        BookingEventBus eventBus = new BookingEventBus();
        ConsoleEmailSender emailSender = new ConsoleEmailSender(out);
        ConsoleSmsSender smsSender = new ConsoleSmsSender(out);
        HousekeepingService housekeeping = new HousekeepingService(
                new InMemoryHousekeepingTaskRepository(), roomRepository, auditLog, clock);
        Set<BookingEventType> stateChanges = EnumSet.complementOf(EnumSet.of(BookingEventType.PAYMENT_DECLINED));
        eventBus.subscribeToAll(new AuditLogListener(auditLog));
        eventBus.subscribe(new EmailNotifier(emailSender), stateChanges);
        eventBus.subscribe(new SmsNotifier(smsSender), stateChanges);
        eventBus.subscribe(new HousekeepingListener(housekeeping), EnumSet.of(BookingEventType.CHECKED_OUT));

        // pricing and refund strategies
        ActivePricingPolicy pricingPolicy = new ActivePricingPolicy(List.of(
                new StandardPricingPolicy(List.of(
                        new SummerSeasonAdjustment(), new LongStayAdjustment(), new MembershipAdjustment())),
                new RamadanOfferPolicy()));
        PricingService pricing = new PricingService(pricingPolicy, new ExtrasDecoratorChain());
        RefundPolicySelector refundPolicies = new RefundPolicySelector(
                new NoticePeriodRefundPolicy(), Map.of(MembershipLevel.GOLD, new FullRefundPolicy()));

        // payment adapters around the unmodified SDKs
        PaymentGatewayRegistry gateways = new PaymentGatewayRegistry(List.of(
                new PayFastAdapter(new PayFastClient(), config.payFastMerchantKey(), config.currency()),
                new GlobalPayAdapter(new GlobalPayGateway(), config.globalPayApiToken(), config.currency())),
                config.paymentProvider());

        // application services
        PaymentService payments = new PaymentService(bookingRepository, gateways, eventBus, clock);
        ReportService reports = new ReportService(bookingRepository, roomRepository, List.of(
                new ConsoleReportPrinter(out), new TextFileReportExporter(config.reportsDirectory())));

        return new HotelSystem(
                new GuestService(new InMemoryGuestRepository()),
                new RoomService(roomRepository),
                new BookingService(bookingRepository, roomRepository, pricing, eventBus, clock),
                payments,
                new StayService(bookingRepository, housekeeping, eventBus, clock),
                new CancellationService(bookingRepository, payments, refundPolicies, eventBus, clock),
                housekeeping,
                reports,
                pricingPolicy,
                gateways,
                new CommandHistory(auditLog),
                auditLog,
                emailSender,
                smsSender,
                clock);
    }

    private static void seedDemoGuests(HotelSystem system) {
        system.guests().register("Ahmad Saleh", "ahmad@mail.com", "0599123456", MembershipLevel.REGULAR);
        system.guests().register("Lina Khalil", "lina@mail.com", null, MembershipLevel.SILVER);
        system.guests().register("Omar Nasser", "omar@mail.com", "0568765432", MembershipLevel.GOLD);
    }
}
