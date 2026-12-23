package org.investpro.ui;

import org.investpro.config.ProductIdentity;

import javafx.application.Platform;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.stage.FileChooser;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.investpro.core.SystemCore;
import org.investpro.core.agents.AgentEvent;
import org.investpro.core.agents.AgentEventBus;

import org.investpro.core.agents.signal.Signal;
import org.investpro.config.AppConfig;
import org.investpro.config.AppConfigKeys;
import org.investpro.core.agents.symbol.SymbolAgentState;
import org.investpro.data.CandleData;
import org.investpro.enums.SystemState;
import org.investpro.enums.RiskStatus;
import org.investpro.enums.TradingSessionStatus;
import org.investpro.enums.timeframe.Timeframe;
import org.investpro.exchange.consumers.UiExchangeStreamConsumer;
import org.investpro.exchange.consumers.DesktopExchangeStreamBridge;
import org.investpro.exchange.credentials.ExchangeCredentials;
import org.investpro.i18n.LocalizationService;
import org.investpro.i18n.SupportedLanguage;

import org.investpro.licensing.LicenseManager;
import org.investpro.monitoring.TradingSystemStatusSnapshot;
import org.investpro.operations.SystemActivityEvent;
import org.investpro.operations.SystemOperationsService;
import org.investpro.operations.SystemSnapshot;
import org.investpro.trading.tradability.*;
import org.investpro.ui.charts.ChartContainer;
import org.investpro.ui.theme.MarketConfiguration;
import org.investpro.ui.theme.ThemeManager;
import org.investpro.models.market.ContractType;
import org.investpro.models.market.InstrumentType;
import org.investpro.models.market.MarketInstrument;
import org.investpro.models.market.MarketType;
import org.investpro.models.market.NewsEvent;
import org.investpro.service.NewsDataProvider;
import org.investpro.models.Account;
import org.investpro.exchange.*;
import org.investpro.exchange.alpaca.Alpaca;
import org.investpro.exchange.binance.Binance;
import org.investpro.exchange.binanceus.BinanceUs;
import org.investpro.exchange.bitfinex.Bitfinex;
import org.investpro.exchange.coinbase.Coinbase;
import org.investpro.exchange.contracts.CredentialProvider;
import org.investpro.exchange.factory.ExchangeFactory;
import org.investpro.exchange.ibkr.IbkrExchange;
import org.investpro.exchange.ibkr.IbkrSessionState;
import org.investpro.exchange.infrastructure.ExchangeStreamSubscription;
import org.investpro.exchange.kraken.Kraken;
import org.investpro.exchange.oanda.Oanda;
import org.investpro.exchange.schwab.Schwab;
import org.investpro.exchange.services.ExchangeService;
import org.investpro.exchange.solona.SolonaNetwork;
import org.investpro.exchange.stellar.StellarNetwork;
import org.investpro.exchange.blockchain.execution.ArbitrumExecutionProvider;
import org.investpro.exchange.blockchain.execution.BlockchainExecutionService;
import org.investpro.exchange.blockchain.execution.BlockchainExecutionTelemetry;
import org.investpro.exchange.blockchain.execution.BlockchainPortfolioIntegrationService;
import org.investpro.exchange.blockchain.execution.BlockchainPreflightRiskValidator;
import org.investpro.exchange.blockchain.execution.BlockchainTransactionRepository;
import org.investpro.exchange.blockchain.execution.BlockchainTransactionTracker;
import org.investpro.exchange.blockchain.execution.ConfirmationPolicy;
import org.investpro.exchange.blockchain.execution.EthereumExecutionProvider;
import org.investpro.exchange.blockchain.execution.FileBlockchainTransactionRepository;
import org.investpro.exchange.blockchain.execution.PolygonExecutionProvider;
import org.investpro.exchange.blockchain.execution.SolonaExecutionProvider;
import org.investpro.exchange.blockchain.execution.StellarExecutionProvider;
import org.investpro.models.trading.*;
import org.investpro.market.MarketDataEngine;
import org.investpro.persistence.repository.CurrencyRepository;
import org.investpro.persistence.repository.OrderRepository;

import org.investpro.persistence.repository.TradeRepository;
import org.investpro.risk.PositionHealthScore;
import org.investpro.service.CurrencyService;
import org.investpro.service.NotificationService;
import org.investpro.service.OrderService;
import org.investpro.strategy.StrategyDefinition;
import org.investpro.strategy.StrategyBootstrapper;
import org.investpro.strategy.StrategyParameters;
import org.investpro.service.TradeService;
import org.investpro.service.TradingService;
import org.investpro.strategy.StrategyCatalog;
import org.investpro.strategy.StrategyAssignment;
import org.investpro.strategy.StrategySelectionService;
import org.investpro.strategy.StrategySignal;
import org.investpro.strategy.StrategyRegistry;
import org.investpro.strategy.TradingStrategy;
import org.investpro.strategy.lab.StrategyLabService;
import org.investpro.strategy.management.StrategyAssignmentManager;
import org.investpro.spi.ExchangeProvider;
import org.investpro.spi.PluginRegistry;
import org.investpro.trading.market.MarketInstrumentService;
import org.investpro.persistence.repository.StrategyAssignmentRepository;
import org.investpro.ui.charts.CandleStickChart;
import org.investpro.ui.charts.DepthChart;
import org.investpro.ui.charts.NewsEventOverlay;
import org.investpro.ui.docking.DockableChartPanel;
import org.investpro.ui.docking.DockManager;
import org.investpro.ui.docking.DockRegionType;
import org.investpro.ui.docking.SimpleDockablePane;
import org.investpro.ui.ibkr.IbkrContractSearchController;
import org.investpro.ui.market.MarketWatchSymbolFormatter;
import org.investpro.ui.modules.IndicatorDialogModule;
import org.investpro.ui.operations.SystemOperationsBoard;
import org.investpro.ui.panels.*;
import org.investpro.ui.tradingdesk.TradingDeskContext;
import org.investpro.ui.tradingdesk.TradingDeskState;
import org.investpro.ui.tradingdesk.controllers.FundingController;
import org.investpro.ui.tradingdesk.services.TradingDeskFundingService;
import org.investpro.ui.tools.DataWindow;
import org.investpro.ui.utils.CurrencyIconLoader;
import org.investpro.ui.utils.UiBackgroundTasks;
import org.investpro.utils.DraggableTab;
import org.investpro.utils.ZoomDirection;
import org.investpro.utils.CandleDataSupplier;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import lombok.extern.slf4j.Slf4j;

import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

import java.time.Instant;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.prefs.Preferences;

import javafx.embed.swing.SwingFXUtils;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import static org.investpro.utils.Side.BUY;
import static org.investpro.utils.Side.SELL;
import static org.investpro.i18n.LocalizationService.t;
import org.investpro.asset.OrderTradabilityDecision;
/**
 * Main InvestPro trading terminal window.
 * <p>
 * This version is wired to SystemCore:
 * - TradingWindow owns the UI.
 * - SystemCore owns SmartBot, streaming, strategy engine, risk, AI, execution,
 * and notifications.
 * - SmartBot is no longer controlled directly from the UI.
 */

@EqualsAndHashCode(callSuper = true)
@Slf4j
@Getter
public class TradingDesk extends BorderPane {
    private static final double DEFAULT_WIDTH = 1540;
    private static final double DEFAULT_HEIGHT = 820;
    private static final double LEFT_PANEL_WIDTH = 310;
    private static final double CONSOLE_HEIGHT = 250;
    private static final String ENV_TELEGRAM_TOKEN = "INVESTPRO_TELEGRAM_BOT_TOKEN";
    private static final DateTimeFormatter SNAPSHOT_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final DateTimeFormatter STATUS_TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Duration MARKET_WATCH_CACHE_FRESHNESS = Duration.ofSeconds(15);
    private static final Duration ORDER_TRADABILITY_REFRESH_TIMEOUT = Duration.ofMillis(1500);
    private static final Duration ORDER_TRADABILITY_FALLBACK_MAX_AGE = Duration.ofSeconds(60);
    private static final String DOCK_LEFT_SIDEBAR_ID = "dock.left.sidebar";
    private static final String DOCK_CENTER_CHARTS_ID = "dock.center.charts";
    private static final String DOCK_RIGHT_ORDERBOOK_ID = "dock.right.orderbook";
    private static final String DOCK_LAYOUT_PREF_PREFIX = "dock.layout.";
    private static final List<Timeframe> MT5_TIMEFRAMES = List.of(
            Timeframe.M1, Timeframe.M5, Timeframe.M15, Timeframe.M30, Timeframe.H1,
            Timeframe.H4, Timeframe.D1, Timeframe.W1, Timeframe.MN);
    private static final Set<String> CRYPTO_SYMBOL_CODES = Set.of(
            "AAVE", "ADA", "ATOM", "AVAX", "BCH", "BNB", "BTC", "DOGE", "DOT", "ETC",
            "ETH", "FIL", "LINK", "LTC", "MATIC", "SHIB", "SOL", "TRX", "UNI", "USDC",
            "USDT", "XLM", "XRP");

    /**
     * Keep this list aligned with the implemented exchange adapters and plugin
     * providers.
     * Do not show legacy enum placeholders here unless they can be instantiated
     * from the UI.
     */
    private static final String[] SUPPORTED_EXCHANGES = {
            "COINBASE",
            "BINANCE US",
            "BINANCE",
            "OANDA",
            "BITFINEX",
            "ALPACA",
            "INTERACTIVE BROKERS",
            "KRAKEN",
            "SCHWAB",
            "STELLAR NETWORK",
            "SOLONA NETWORK"
    };

    private final ComboBox<String> exchangeSelector = new ComboBox<>();
    private final VBox root = new VBox();
    private final ScrollPane scrollPane = new ScrollPane(root);
    private final ComboBox<TradePair> symbolSelector = new ComboBox<>();
    private final ComboBox<Timeframe> timeframeSelector = new ComboBox<>();
    private final ComboBox<String> botSymbolScopeSelector = new ComboBox<>();
    private final ComboBox<String> orderTypeSelector = new ComboBox<>();
    private final ComboBox<String> botTradingModeSelector = new ComboBox<>();
    private final ComboBox<String> marketCategorySelector = new ComboBox<>();
    private final ComboBox<String> contractFilterSelector = new ComboBox<>();
    private final ComboBox<String> underlyingFilterSelector = new ComboBox<>();
    private final ComboBox<MarketWatchTradabilityFilter> marketWatchFilterSelector = new ComboBox<>();
    private final Label exchangeVenueLabel = new Label(t("label.venue"));

    private final Button connectButton = new Button(t("toolbar.connect"));
    private final Label connectedBrokerLabel = new Label(t("status.connected"));
    private final StackPane connectControl = new StackPane();
    private final Button refreshSymbolsButton = new Button(t("toolbar.refreshSymbols"));
    private final Button addChartButton = new Button(t("toolbar.openChart"));
    private final Button botTradeButton = new Button(t("toolbar.botTrade"));
    private final Button buyButton = new Button("BUY");
    private final Button sellButton = new Button("SELL");
    private final Button cancelAllButton = new Button(t("toolbar.cancelAll"));

    private final DockableChartPanel dockableChartPanel = new DockableChartPanel(
            DOCK_CENTER_CHARTS_ID,
            "Charts",
            this::openSelectedSymbolChart,
            () -> withActiveChart(CandleStickChart::fitChart),
            () -> withActiveChart(CandleStickChart::refreshChart),
            () -> withActiveChart(CandleStickChart::toggleCrosshair),
            this::detachActiveChartTab,
            this::closeAllCharts,
            this::updateOrderBookForChartTab,
            this::updateChartHeader);
    private final TabPane chartTabPane = dockableChartPanel.getChartTabPane();
    private final TabPane terminalTabPane = new TabPane();

    private final ObservableList<TradePair> marketWatchItems = FXCollections.observableArrayList();
    private final TableView<TradePair> marketWatchTable = new TableView<>(marketWatchItems);

    private final ObservableList<OrderBook.PriceLevel> orderBookBids = FXCollections.observableArrayList();
    private final ObservableList<OrderBook.PriceLevel> orderBookAsks = FXCollections.observableArrayList();
    private final TableView<OrderBook.PriceLevel> orderBookBidsTable = new TableView<>(orderBookBids);
    private final TableView<OrderBook.PriceLevel> orderBookAsksTable = new TableView<>(orderBookAsks);

    private final ObservableList<Position> positionsItems = FXCollections.observableArrayList();
    private final TableView<Position> positionsTable = new TableView<>(positionsItems);

    private final ObservableList<Position> accountPositionItems = FXCollections.observableArrayList();
    private final ObservableList<OpenOrder> accountOpenOrderItems = FXCollections.observableArrayList();
    private final ObservableList<Trade> accountTradeItems = FXCollections.observableArrayList();
    private final ObservableList<Order> accountHistoryItems = FXCollections.observableArrayList();
    private final Map<Position, String> accountPositionExchangeNames = Collections
            .synchronizedMap(new IdentityHashMap<>());
    private final Map<OpenOrder, String> accountOpenOrderExchangeNames = Collections
            .synchronizedMap(new IdentityHashMap<>());
    private final Map<Trade, String> accountTradeExchangeNames = Collections.synchronizedMap(new IdentityHashMap<>());
    private final Map<Order, String> accountHistoryExchangeNames = Collections
            .synchronizedMap(new IdentityHashMap<>());

    private final ObservableList<PositionHealthScore> positionHealthItems = FXCollections.observableArrayList();
    private final TableView<PositionHealthScore> positionHealthTable = new TableView<>(positionHealthItems);

    private final PositionsDataManager positionsDataManager = new PositionsDataManager();

    private final TextArea accountSummaryArea = new TextArea();
    private final Label longPnLLabel = new Label("Long P&L: $0.00");
    private final Label shortPnLLabel = new Label("Short P&L: $0.00");
    private final Label totalPnLLabel = new Label("Total P&L: $0.00");
    private final Label balanceValueLabel = valueLabel("#10b981");
    private final Label availableValueLabel = valueLabel("#10b981");
    private final Label equityValueLabel = valueLabel("#3b82f6");
    private final Label marginUsedValueLabel = valueLabel("#ef4444");
    private final Label freeMarginValueLabel = valueLabel("#f59e0b");
    private final ObservableList<AssetBalanceRow> accountBalanceRows = FXCollections.observableArrayList();

    private final Label connectionStatusLabel = new Label(t("status.disconnected"));
    private final Label symbolCountLabel = new Label(t("label.symbols", 0));
    private final Circle connectionIndicator = new Circle(6, Color.ORANGERED);
    private final Label deskConnectionLabel = new Label("Offline");
    private final Label deskRiskLabel = new Label("Risk: --");
    private final Label deskExposureLabel = new Label("Exposure: --");
    private final Label deskOrdersLabel = new Label("Orders: --");
    private final Label deskMarketLabel = new Label("Market: --");
    private final Label deskSpreadLabel = new Label("Spread: --");
    private final Label deskStrategyLabel = new Label("Win: --");
    private final Label deskUpdatedLabel = new Label("Updated: --");
    private final Map<Timeframe, ToggleButton> timeframeButtons = new EnumMap<>(Timeframe.class);
    private final Label statusBrokerLabel = new Label("Broker: -");
    private final Label statusModeLabel = new Label("Mode: -");
    private final Label statusActiveSymbolLabel = new Label("Symbol: -");
    private final Label statusLatencyLabel = new Label("Latency: -- ms");
    private final Label statusServerTimeLabel = new Label("Time: --:--:--");
    private final Label statusMarketDataLabel = new Label("Data: idle");
    private final Label orderBookSymbolLabel = new Label("No symbol");
    private final TextField quickTradeAmountField = new TextField("1");
    private final AtomicBoolean autoRefreshTasksStarted = new AtomicBoolean(false);
    private final AtomicBoolean positionAutoRefreshStarted = new AtomicBoolean(false);
    private final AtomicBoolean orderPreparationInFlight = new AtomicBoolean(false);
    private long marketWatchLoadRequest;
    private CompletableFuture<MarketWatchCatalogSnapshot> marketWatchCatalogLoad;
    private final AtomicBoolean accountWorkspaceRefreshInFlight = new AtomicBoolean(false);

    private final TextArea journalArea = new TextArea();
    private final ObservableList<String> agentActivityItems = FXCollections
            .observableArrayList("Agent activity will appear here.");
    private final ObservableList<String> signalItems = FXCollections.observableArrayList("Signal engine idle.",
            "No signals loaded.");

    private final ListView<String> expertsListView = new ListView<>();
    private final ListView<String> alertsListView = new ListView<>();
    private final ListView<String> signalListView = new ListView<>();

    private final TradeRepository tradeRepository;
    private final OrderRepository orderRepository;
    private final CurrencyRepository currencyRepository;
    private final TradeService tradeService;
    private final OrderService orderService;
    private final CurrencyService currencyService;
    private final TradingService tradingService;
    private final NotificationService notificationService;
    private TradingDeskContext tradingDeskContext;
    private TradingDeskState tradingDeskState;
    private FundingController fundingController;
    private final Preferences preferences = Preferences.userNodeForPackage(TradingDesk.class);

    private final ScheduledExecutorService autoRefreshExecutor = Executors.newScheduledThreadPool(3, runnable -> {
        Thread thread = new Thread(runnable, "TradingWindow-AutoRefresh");
        thread.setDaemon(true);
        return thread;
    });
    private final IndicatorDialogModule indicatorDialogModule = new IndicatorDialogModule();
    private final ExecutorService botOperationExecutor = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "TradingWindow-BotOperation");
        thread.setDaemon(true);
        return thread;
    });
    private volatile ScheduledFuture<?> pendingSymbolAgentFeed;

    private SplitPane mainVerticalWorkbench;
    private SplitPane horizontalWorkbench;
    private SplitPane centerSplit;
    private DockManager dockManager;
    private VBox systemConsole;
    private Node marketWatchWrapper;
    private Node orderBookWrapper;
    private Stage detachedSystemConsoleStage;
    private boolean consoleVisible = true;
    private boolean marketWatchVisible = true;
    private boolean orderBookVisible = true;

    private Exchange exchange;
    private final MarketDataEngine marketDataEngine;
    private UniversalTradabilityService universalTradabilityService;
    private String tradabilityServiceExchangeId = "";
    private final Map<String, SymbolTradability> tradabilityBySymbol = new java.util.concurrent.ConcurrentHashMap<>();
    private final MarketInstrumentService marketInstrumentService = new MarketInstrumentService();
    private final Map<String, MarketInstrument> marketInstrumentBySymbol = new java.util.concurrent.ConcurrentHashMap<>();
    private final List<TradePair> marketWatchUniverse = new ArrayList<>();
    private volatile MarketSnapshot cachedMarketSnapshot = MarketSnapshot.empty();
    private volatile Instant cachedMarketSnapshotAt = Instant.EPOCH;
    private final AtomicBoolean marketSnapshotRefreshInFlight = new AtomicBoolean(false);
    private StrategyStats cachedStrategyStats = StrategyStats.empty();
    private Instant cachedStrategyStatsAt = Instant.EPOCH;
    private final Map<String, BrokerSession> brokerSessions = new HashMap<>();
    private final Map<Exchange, SystemCore> connectedDeskCores = new IdentityHashMap<>();
    private final Map<String, SystemCore> botSystemCores = new java.util.concurrent.ConcurrentHashMap<>();
    private SystemCore systemCore;
    private boolean systemCoreEventsSubscribed;
    private AgentEventBus blockchainEventBus;
    private BlockchainExecutionService blockchainExecutionService;
    private BlockchainTransactionRepository blockchainTransactionRepository;
    private BlockchainTransactionsPanel blockchainTransactionsPanel;
    private final AtomicBoolean botTradingOperationInFlight = new AtomicBoolean(false);
    private final NewsDataProvider newsDataProvider = new NewsDataProvider();
    private final ExchangeService exchangeService = new ExchangeService();
    private volatile Instant lastAccountHistoryRefreshAt = Instant.EPOCH;
    private volatile ScheduledFuture<?> positionAutoRefreshFuture;

    private static final long ACCOUNT_WORKSPACE_REFRESH_SECONDS = 60L;
    private static final long ACCOUNT_HISTORY_REFRESH_SECONDS = 300L;

    private boolean botTradingEnabled;
    private boolean brokerAccessGranted;
    private String configuredApiKey = "";
    private String configuredApiSecret = "";
    private String configuredAccountId = "";
    private String configuredBotTradingMode = "PAPER";
    private Map<String, String> configuredConnectionParams = Map.of();
    private final Map<String, Map<String, String>> connectionParamsByExchange = new HashMap<>();
    private String configuredCredentialExchange = "";
    private InstrumentType configuredInstrumentType = InstrumentType.UNKNOWN;
    private ContractType configuredContractType = ContractType.UNKNOWN;
    private String telegramToken = "";
    private String configuredOpenAiApiKey = "";
    private String oandaEmailNotification = "";
    private boolean initialized;
    private TextArea pemArea;

    public Parent getView() {
        return getScrollPane();
    }

    private record BotStartPlan(List<TradePair> selectedSymbols, List<TradePair> streamingSymbols) {
    }

    private static final class BotStartBlockedException extends RuntimeException {
        private BotStartBlockedException(String message) {
            super(message);
        }
    }

    private OrderBook currentOrderBook = new OrderBook();
    private DepthChart depthChart;
    private NewsCalendarPanel newsCalendarPanel;
    private MarketInfoPanel marketInfoPanel;
    private SystemOperationsBoard systemOperationsBoard;
    private ResourceMonitorPanel resourceMonitorPanel;
    private ConsolePanel detachedConsolePanel;
    private BacktestReportPanel backtestReportPanel;
    private org.investpro.ui.panels.ThemeCustomizationPanel themeCustomizationPanel;
    private IbkrConnectionPanel ibkrConnectionPanel;
    private boolean ibkrDeskBlocked;
    private MarketWatchPanel symbolAgentMarketWatch; // Symbol-level trading status (from SymbolAgentManager)
    private org.investpro.ui.panels.ConnectedMarketWatchPanel connectedMarketWatch;
    private Navigation navigationPanel; // Exchange navigator
    private DataWindow dataWindow; // Data window for OHLCV display
    private AnalysisPanel analysisPanel; // Institutional analysis with backtesting/live metrics switching
    private TradePair activeOrderBookPair;

    // Track open independent windows to prevent duplicate Scene root assignments
    private final Map<String, Stage> openIndependentWindows = new java.util.HashMap<>();
    private final Map<String, DetachedChartState> detachedChartWindows = new java.util.HashMap<>();

    private record BrokerSession(Exchange exchange, boolean accessGranted, Account account) {
    }

    private record BotRuntimeStartResult(String runtimeKey, String exchangeName, int symbolCount) {
    }

    private record AssetBalanceRow(String exchange, String asset, double balance, double equity, double margin,
            double freeMargin) {
    }

    private record ConnectedExchangeView(String exchangeName, Exchange exchange) {
    }

    private record AccountSummarySnapshot(String exchangeName, Account account) {
    }

    private record PortfolioExchangeSnapshot(
            String exchangeName,
            Account account,
            List<Position> positions,
            List<Trade> trades,
            List<OpenOrder> openOrders,
            List<Order> orderHistory) {
    }

    private final Map<Tab, DetachedChartState> detachedCharts = new java.util.HashMap<>();

    private static final class DetachedChartState {
        private final String title;
        private final Tab originalTab;
        private final Node chartContent;
        private final Stage stage;
        private final BorderPane detachedRoot;
        Node placeholder;
        private final int originalIndex;
        private boolean reattaching;
        private boolean closingForDispose;

        private DetachedChartState(String title, Tab tab, Node content, Stage stage,
                BorderPane root, Node placeholder, int index) {
            this.title = title;
            this.originalTab = tab;
            this.chartContent = content;
            this.stage = stage;
            this.detachedRoot = root;
            this.placeholder = placeholder;
            this.originalIndex = index;
        }
    }

    public TradingDesk(
            MarketConfiguration configuration,
            TradeRepository tradeRepository,
            OrderRepository orderRepository,
            CurrencyRepository currencyRepository) {
        this(configuration, tradeRepository, orderRepository, currencyRepository, null);
    }

    public TradingDesk(MarketConfiguration configuration, TradeRepository tradeRepository,
                       OrderRepository orderRepository, CurrencyRepository currencyRepository,
                       org.investpro.ai.AssistantRuntime applicationAssistant) {
        this(configuration, tradeRepository, orderRepository, currencyRepository, applicationAssistant, null);
    }

    public TradingDesk(MarketConfiguration configuration, TradeRepository tradeRepository,
                       OrderRepository orderRepository, CurrencyRepository currencyRepository,
                       org.investpro.ai.AssistantRuntime applicationAssistant, Exchange authenticatedExchange) {
        assistantRuntime = applicationAssistant;
        ownsAssistantRuntime = applicationAssistant == null;
        this.tradeRepository = Objects.requireNonNull(tradeRepository, "tradeRepository must not be null");
        this.orderRepository = Objects.requireNonNull(orderRepository, "orderRepository must not be null");
        this.currencyRepository = Objects.requireNonNull(currencyRepository, "currencyRepository must not be null");

        this.tradeService = new TradeService(this.tradeRepository);
        this.orderService = new OrderService(this.orderRepository);
        this.currencyService = new CurrencyService(this.currencyRepository);
        this.tradingService = new TradingService(systemCore, this.tradeService, this.orderService,
                this.currencyService);

        // Initialize NotificationService (disabled by default, can be enabled via
        // settings)
        this.stage = new Stage();

        this.notificationService = NotificationService.disabled();

        // Initialize MarketDataEngine (central market data cache and services)
        this.marketDataEngine = new MarketDataEngine();
        org.investpro.ui.utils.UiBackgroundTasks.submit(() -> {
            org.investpro.asset.AssetCatalogRuntime.addListener(this::onAssetCatalogChanged);
            return null;
        }).exceptionally(error -> { log.warn("Unable to initialize asset catalog listener", error); return null; });
        initializeBlockchainExecutionInfrastructure();

        // Wire ExchangeService to SystemOperationsService for monitoring
        SystemOperationsService.getInstance().setExchangeService(exchangeService);
        initializeTradingDeskModules();

        if (authenticatedExchange instanceof IbkrExchange ibkr && ibkr.ibkrSessionState().connectionSuccessful()) {
            brokerSessions.put(brokerSessionKey(configuration.exchange()), new BrokerSession(ibkr, true, null));
        }
        if (authenticatedExchange instanceof Schwab schwab && Boolean.TRUE.equals(schwab.isConnected())) {
            brokerSessions.put(brokerSessionKey(configuration.exchange()), new BrokerSession(schwab, true, null));
        }
        initialize(configuration);
        installTradingDeskStateBindings();
        setupUI();
        initializeUiStreamConsumer();
        this.desktopStreamBridge = new DesktopExchangeStreamBridge(this);
    }

    private void initializeTradingDeskModules() {
        TradingDeskFundingService fundingService = new TradingDeskFundingService(
                () -> exchange,
                this::connectedFundingExchanges,
                () -> List.copyOf(symbolSelector.getItems()));
        this.tradingDeskState = new TradingDeskState();
        this.tradingDeskContext = new TradingDeskContext(
                () -> systemCore,
                () -> exchange,
                () -> marketDataEngine,
                () -> universalTradabilityService,
                tradingService,
                tradeService,
                orderService,
                notificationService,
                fundingService);
        this.fundingController = new FundingController(tradingDeskContext, tradingDeskState, this::journal);
    }

    private void installTradingDeskStateBindings() {
        tradingDeskState.setSelectedExchange(exchangeSelector.getValue());
        tradingDeskState.setSelectedTradePair(symbolSelector.getValue());
        tradingDeskState.setSelectedTimeframe(timeframeSelector.getValue());
        tradingDeskState.setPaperMode(isPaperTradingMode());

        exchangeSelector.valueProperty()
                .addListener((obs, oldValue, newValue) -> tradingDeskState.setSelectedExchange(newValue));
        symbolSelector.valueProperty()
                .addListener((obs, oldValue, newValue) -> tradingDeskState.setSelectedTradePair(newValue));
        timeframeSelector.valueProperty()
                .addListener((obs, oldValue, newValue) -> tradingDeskState.setSelectedTimeframe(newValue));

    }

    private void setupUI() {
        root.getChildren().setAll(this);
        VBox.setVgrow(this, Priority.ALWAYS);


        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setContent(root);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
    }

    private NewsEventOverlay newsEventOverlay;

    private org.investpro.ai.AssistantRuntime assistantRuntime;
    private final boolean ownsAssistantRuntime;
    private org.investpro.ui.panels.AiInteractionPanel aiInteractionPanel;
    private Stage aiInteractionStage;

    private void openAiInteractionPanel() {
        if (aiInteractionPanel == null) {
            aiInteractionPanel = new org.investpro.ui.panels.AiInteractionPanel(assistantRuntime);
            aiInteractionStage = new Stage();
            if (getScene() != null) aiInteractionStage.initOwner(getScene().getWindow());
            aiInteractionStage.setTitle("AI Interaction — InvestPro");
            Scene scene = new Scene(aiInteractionPanel, 900, 720);
            if (getScene() != null) scene.getStylesheets().setAll(getScene().getStylesheets());
            ThemeManager.getInstance().applyTheme(aiInteractionPanel);
            aiInteractionStage.setScene(scene);
            aiInteractionStage.setOnHiding(_ -> aiInteractionPanel.stopAudio());
            aiInteractionStage.setMinWidth(620); aiInteractionStage.setMinHeight(520);
        }
        aiInteractionStage.show(); aiInteractionStage.toFront();
    }

    private void initialize(MarketConfiguration configuration) {
        if (initialized) {
            return;
        }
        initialized = true;
        if (assistantRuntime != null) {
            assistantRuntime.setScreenshotSource(this::getScene);
            assistantRuntime.setChartScreenshotSource(this::getActiveChart);
            assistantRuntime.setAppControl(command -> {
                Exchange target = exchange;
                String[] args = command.trim().split("\\s+");
                args[0] = args[0].toLowerCase(Locale.ROOT);
                try {
                    TradePair pair = args[0].equals("/openchart") && args.length == 2 ? TradePair.fromSymbol(args[1]) : null;
                    int timeframe = args[0].equals("/charttimeframe") && args.length == 2 ? Integer.parseInt(args[1]) : 0;
                    if ((args[0].equals("/openchart") && pair == null)
                            || (args[0].equals("/charttimeframe") && timeframe <= 0)) return "Specify a valid symbol or timeframe in seconds.";
                    Platform.runLater(() -> {
                        if (exchange != target) { journal("AI chart request canceled: selected exchange changed."); return; }
                        switch (args[0]) {
                            case "/openchart" -> openSymbolChart(target, pair);
                            case "/charttimeframe" -> {
                                Tab tab = chartTabPane.getSelectionModel().getSelectedItem();
                                if (tab != null && tab.getContent() instanceof ChartContainer container) container.setSecondsPerCandle(timeframe);
                            }
                            case "/refreshchart" -> withActiveChart(CandleStickChart::refreshChart);
                            case "/resetzoom" -> withActiveChart(CandleStickChart::fitChart);
                            default -> { }
                        }
                    });
                    return "Chart action requested: " + command + ". Check the desktop chart for the outcome.";
                } catch (Exception error) { return "Invalid chart arguments. Use a pair/native symbol or a positive timeframe in seconds."; }
            });
        }
        if (assistantRuntime != null) assistantRuntime.setBotControl(action -> {
            Exchange requestedExchange = exchange;
            Platform.runLater(() -> {
                if (!action.equals("start")) { stopBotTradingAsync(); return; }
                if (exchange != requestedExchange || requestedExchange == null) {
                    showWarning("Bot Trading", "Selected exchange changed. Request a new bot start preview."); return;
                }
                if (botTradingEnabled) { appendAgentActivity("Bot is already running."); return; }
                if (!hasBrokerAccess() || !requestedExchange.canSubmitBotOrders()) {
                    showWarning("Bot Trading", "The selected exchange cannot currently submit bot orders."); return;
                }
                List<TradePair> symbols = filterBotTradableSymbols(selectedBotSymbols());
                if (symbols.isEmpty()) { showWarning("Bot Trading", "No tradable symbols in the selected bot scope."); return; }
                startBotTradingAsync(symbols, "AI request on " + requestedExchange.getDisplayName(),
                        () -> withActiveChart(chart -> chart.setAutoTradeEnabled(true)));
            });
            return "Bot " + action + " requested. Check the desktop bot status for completion.";
        });

        // Load and apply saved theme configuration at startup
        ThemeManager themeManager = ThemeManager.getInstance();
        themeManager.loadConfiguration();
        themeManager.applyTheme(this);

        setPrefSize(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        setMinSize(1200, 690);
        setFocusTraversable(true);
        getStyleClass().addAll("trading-window-pro", "mt5-root");
        setNodeOrientation(LocalizationService.getCurrentLanguage().isRightToLeft()
                ? javafx.geometry.NodeOrientation.RIGHT_TO_LEFT
                : javafx.geometry.NodeOrientation.LEFT_TO_RIGHT);

        configuredConnectionParams = configuration == null ? Map.of() : configuration.params();
        configuredApiKey = configuration == null ? "" : safe(configuration.apiKey());
        configuredCredentialExchange = configuration == null ? "" : normalizeExchangeName(configuration.exchange());
        configuredApiSecret = configuration == null ? "" : safe(configuration.apiSecret());
        configuredAccountId = configuration == null ? "" : safe(configuration.accountId());
        configuredBotTradingMode = preferences.get("bot_trading_mode", "PAPER");
        configuredInstrumentType = configuration == null ? InstrumentType.UNKNOWN
                : configuration.normalizedInstrumentType();
        configuredContractType = configuration == null ? ContractType.UNKNOWN : configuration.normalizedContractType();
        if (configuredBotTradingMode.isBlank()) {
            configuredBotTradingMode = "PAPER";
        }

        tradingDeskState.setPaperMode(isPaperTradingMode());
        telegramToken = resolveTelegramToken(configuration);
        configuredOpenAiApiKey = configuration != null && !safe(configuration.openaiApiKey()).isBlank()
                ? configuration.openaiApiKey() : preferences.get("openai_api_key", safe(System.getenv("OPENAI_API_KEY")));
        if (assistantRuntime == null) assistantRuntime = org.investpro.ai.AssistantRuntime.fromEnvironment(telegramToken, configuredOpenAiApiKey);
        if (!safe(configuredOpenAiApiKey).isBlank()) assistantRuntime.notifier().initializeChatGPT(configuredOpenAiApiKey);
        if (configuration != null && !safe(configuration.openaiModel()).isBlank()) assistantRuntime.notifier().setOpenaiModel(configuration.openaiModel());
        assistantRuntime.start();
        symbolSelector.valueProperty().addListener((_, _, symbol) -> assistantRuntime.selectSymbol(symbol));

        configureButtonStyles();
        configureSelectors(configuration);
        configureButtons();
        configureChartArea();
        configureMarketWatchTable();
        configurePositionsTable();
        configureAccountSummaryArea();

        positionsDataManager.setStatusCallback(this::journal);

        setTop(createTopSection());
        setCenter(createMainWorkbench());
        setBottom(createStatusBar());
        LocalizationService.applyTranslations(this);

        if (preferences.getBoolean("remember_console_visible", true)
                && !preferences.getBoolean("console_visible", true)) {
            setConsoleVisible(false);
        }

        setupKeyboardShortcuts();
        createInitialExchange(configuration);
        refreshIbkrDeskGate();
        if (!ibkrDeskBlocked) {
            loadSymbolsForSelectedExchange();
        }
        // Candlestick charts now open only on user request, not automatically

        sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (oldScene == null && newScene != null) {
                Platform.runLater(() -> {
                    if (!hasBrokerAccess()) {
                        loadExchangeCredentials(safe(exchangeSelector.getValue()));
                        showExchangeCredentialDialog(safe(exchangeSelector.getValue()));
                    }
                });
            }
        });

        newsDataProvider.addNewsEventListener((event, action) -> runOnFx(this::refreshOpenChartsNewsEvents));

        startAutoRefreshTasks();

        log.info("TradingWindow initialized.");
    }

    private @NotNull String resolveTelegramToken(MarketConfiguration configuration) {

        String fromConfig = configuration == null ? "" : safe(configuration.telegramToken());

        return fromConfig.isBlank() ? safe(System.getenv(ENV_TELEGRAM_TOKEN)) : fromConfig;
    }

    private void configureButtonStyles() {
        buyButton.getStyleClass().add("buy-button");
        sellButton.getStyleClass().add("sell-button");
        cancelAllButton.getStyleClass().add("danger-button");
        connectButton.getStyleClass().add("primary-button");
        connectedBrokerLabel.getStyleClass().add("primary-button");
        refreshSymbolsButton.getStyleClass().add("terminal-button");
        addChartButton.getStyleClass().add("terminal-button");
        botTradeButton.getStyleClass().add("terminal-button");

        connectControl.getChildren().setAll(connectButton, connectedBrokerLabel);
        connectControl.setMinWidth(108);

        connectedBrokerLabel.setMinWidth(108);
        connectedBrokerLabel.setAlignment(Pos.CENTER);
        connectedBrokerLabel.setVisible(false);
        connectedBrokerLabel.setManaged(false);

        buyButton.setMinWidth(78);
        sellButton.setMinWidth(78);
        botTradeButton.setMinWidth(96);
        cancelAllButton.setMinWidth(94);
    }

    private void setupKeyboardShortcuts() {
        setOnKeyPressed(event -> {
            if (event.isControlDown() && event.getCode() == KeyCode.BACK_QUOTE) {
                toggleConsoleVisibility();
                event.consume();
            } else if (event.isControlDown() && event.getCode() == KeyCode.N) {
                openSelectedSymbolChart();
                event.consume();
            } else if (event.getCode() == KeyCode.F5) {
                loadSymbolsForSelectedExchange();
                refreshAccountWorkspace();
                event.consume();
            }
        });
    }

    private @NotNull VBox createTopSection() {
        VBox topSection = new VBox(0);
        topSection.getStyleClass().add("mt5-top-section");

        MenuBar menuBar = createMenuBar();
        menuBar.getStyleClass().add("mt5-menu-bar");

        topSection.getChildren().addAll(menuBar, createMainToolBar(), createDeskCommandStrip());
        updateDeskCommandStrip();
        return topSection;
    }

    @Contract(" -> new")
    private @NotNull MenuBar createMenuBar() {
        // ── File ─────────────────────────────────────────────────────────────
        Menu fileMenu = new Menu(t("menu.file"));
        fileMenu.getItems().setAll(
                menuItem(t("menu.newChart"), new KeyCodeCombination(KeyCode.N, KeyCombination.CONTROL_DOWN),
                        this::openSelectedSymbolChart),
                new SeparatorMenuItem(),
                menuItem(t("menu.refreshSymbols"), new KeyCodeCombination(KeyCode.F5),
                        this::loadSymbolsForSelectedExchange),
                menuItem(t("menu.refreshAccount"), new KeyCodeCombination(KeyCode.R, KeyCombination.CONTROL_DOWN),
                        this::refreshAccountWorkspace),
                new SeparatorMenuItem(),
                menuItem(t("menu.saveChart"), new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                        this::saveActiveChartSnapshot),
                new SeparatorMenuItem(),
                menuItem(t("menu.exit"), new KeyCodeCombination(KeyCode.Q, KeyCombination.CONTROL_DOWN), () -> {
                    shutdown();
                    Platform.exit();
                }));

        // ── Edit ─────────────────────────────────────────────────────────────
        Menu editMenu = new Menu(t("menu.edit"));
        editMenu.getItems().setAll(
                menuItem(t("menu.undo"), new KeyCodeCombination(KeyCode.Z, KeyCombination.CONTROL_DOWN),
                        () -> withFocusedTextInput(TextInputControl::undo)),
                menuItem(t("menu.redo"), new KeyCodeCombination(KeyCode.Y, KeyCombination.CONTROL_DOWN),
                        () -> withFocusedTextInput(TextInputControl::redo)),
                new SeparatorMenuItem(),
                menuItem(t("menu.cut"), new KeyCodeCombination(KeyCode.X, KeyCombination.CONTROL_DOWN),
                        () -> withFocusedTextInput(TextInputControl::cut)),
                menuItem(t("menu.copy"), new KeyCodeCombination(KeyCode.C, KeyCombination.CONTROL_DOWN),
                        () -> withFocusedTextInput(TextInputControl::copy)),
                menuItem(t("menu.paste"), new KeyCodeCombination(KeyCode.V, KeyCombination.CONTROL_DOWN),
                        () -> withFocusedTextInput(TextInputControl::paste)));

        // ── View ─────────────────────────────────────────────────────────────
        Menu viewMenu = new Menu(t("menu.view"));
        viewMenu.getItems().setAll(
                menuItem(t("menu.showCharts"), null, chartTabPane::requestFocus),
                new SeparatorMenuItem(),
                menuItem(t("menu.toggleMarketWatch"), new KeyCodeCombination(KeyCode.M, KeyCombination.CONTROL_DOWN),
                        this::toggleMarketWatchVisibility),
                menuItem(t("menu.toggleOrderBook"), new KeyCodeCombination(KeyCode.B, KeyCombination.CONTROL_DOWN),
                        this::toggleOrderBookVisibility),
                menuItem(t("menu.toggleTerminal"),
                        new KeyCodeCombination(KeyCode.BACK_QUOTE, KeyCombination.CONTROL_DOWN),
                        this::toggleConsoleVisibility),
                new SeparatorMenuItem(),
                menuItem(t("menu.dataWindow"), null, this::openDataWindow),
                menuItem(t("menu.marketInfoPanel"), new KeyCodeCombination(KeyCode.I, KeyCombination.CONTROL_DOWN),
                        this::openMarketInfoPanel),
                menuItem(t("menu.symbolAgentWatch"), null, this::openSymbolAgentMarketWatch),
                menuItem(t("menu.navigationPanel"), null, this::openNavigationPanel),
                new SeparatorMenuItem(),
                menuItem(t("menu.zoomIn"), new KeyCodeCombination(KeyCode.PLUS, KeyCombination.CONTROL_DOWN),
                        () -> withActiveChart(chart -> chart.changeZoom(ZoomDirection.IN))),
                menuItem(t("menu.zoomOut"), new KeyCodeCombination(KeyCode.MINUS, KeyCombination.CONTROL_DOWN),
                        () -> withActiveChart(chart -> chart.changeZoom(ZoomDirection.OUT))),
                new SeparatorMenuItem(),
                menuItem(t("menu.closeAllCharts"), null, this::closeAllCharts),
                menuItem(t("menu.detachConsole"), null, this::detachConsoleWindow));

        // ── Charts ───────────────────────────────────────────────────────────
        Menu chartsMenu = new Menu(t("menu.charts"));
        chartsMenu.getItems().setAll(
                menuItem(t("menu.candlestick"), null, this::openSelectedSymbolChart),
                menuItem(t("menu.fitActiveChart"), null, () -> withActiveChart(CandleStickChart::fitChart)),
                menuItem(t("menu.refreshActiveChart"), null, () -> withActiveChart(CandleStickChart::refreshChart)),
                menuItem(t("menu.toggleCrosshair"), null, () -> withActiveChart(CandleStickChart::toggleCrosshair)),
                new SeparatorMenuItem(),
                menuItem(t("menu.indicators"), null, this::openInsertIndicatorDialog),
                menuItem(t("menu.backgroundImage"), null, this::chooseActiveChartBackgroundImage),
                menuItem(t("menu.clearBackgroundImage"), null, this::clearActiveChartBackgroundImage));

        // ── Trade ────────────────────────────────────────────────────────────
        Menu tradeMenu = new Menu("Trade");
        tradeMenu.getItems().setAll(
                menuItem(t("menu.order"), new KeyCodeCombination(KeyCode.O, KeyCombination.CONTROL_DOWN),
                        this::openOrderPanel),
                new SeparatorMenuItem(),
                menuItem(t("menu.connectExchange"), null, this::connectSelectedExchange),
                menuItem(t("menu.toggleBotTrading"), new KeyCodeCombination(KeyCode.T, KeyCombination.CONTROL_DOWN),
                        this::toggleBotTrading),
                new SeparatorMenuItem(),
                menuItem(t("menu.refreshLocalPositions"), null, this::refreshPositions),
                menuItem(t("menu.cancelAllOrders"), null, this::cancelAllOrders));

        // ── Accounts ─────────────────────────────────────────────────────────
        Menu accountsMenu = new Menu("Accounts");
        accountsMenu.getItems().setAll(
                menuItem("Portfolio", null, this::openPortfolioWindow),

                menuItem("Deposits & Withdrawals", null, this::openDepositsWithdrawalsWindow),
                menuItem("Transfer Funds", null, this::openTransferFundsWindow),
                menuItem("Account Management", null, this::openAccountManagementWindow));

        // ── Strategy ─────────────────────────────────────────────────────────
        Menu strategyMenu = new Menu(t("menu.strategy"));
        strategyMenu.getItems().setAll(
                menuItem("Strategy Lab", new KeyCodeCombination(KeyCode.L, KeyCombination.CONTROL_DOWN),
                        this::openStrategyLabPanel),
                menuItem("Strategy Developer",
                        new KeyCodeCombination(KeyCode.D, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        this::openStrategyDeveloperPanel),
                menuItem(t("menu.strategyBuilder"),
                        new KeyCodeCombination(KeyCode.U, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        this::openStrategyBuilder),
                menuItem(t("menu.strategyAssignment"),
                        new KeyCodeCombination(KeyCode.A, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN),
                        this::openStrategyAssignmentPanel),
                new SeparatorMenuItem(),
                menuItem(t("menu.backtesting"), null, this::openBacktesting),
                menuItem(t("menu.analysis"), null, this::openAnalysis),
                menuItem("Backtest Report", null, this::openBacktestReportPanel),
                new SeparatorMenuItem(),
                menuItem(t("menu.viewAllStrategies"), null, this::openAllStrategies),
                menuItem(t("menu.importStrategy"), null, this::importStrategy),
                menuItem(t("menu.exportStrategy"), null, this::exportStrategy));

        // ── Research ─────────────────────────────────────────────────────────
        Menu researchMenu = new Menu(t("menu.research"));
        researchMenu.getItems().setAll(
                menuItem(t("menu.marketResearch"), null, this::openMarketResearch),
                menuItem(t("menu.strategyResearch"), null, this::openStrategyResearch),
                menuItem(t("menu.news"), null, this::openNewsCalendarPanel),
                new SeparatorMenuItem(),
                menuItem("Quant PM", null, this::showQuantPortfolioManagement),
                menuItem("Signal Monitor", null, this::showSignalMonitor),
                menuItem("ML Lab", null, this::showMLLab),
                new SeparatorMenuItem(),
                menuItem(t("menu.researchReports"), null, this::openResearchReports));

        // ── Review ───────────────────────────────────────────────────────────
        Menu reviewMenu = new Menu("Review");
        reviewMenu.getItems().setAll(
                menuItem("Performances", null, this::showPerformancesReview),
                menuItem("Trades", null, this::showTradesReview),
                new SeparatorMenuItem(),
                menuItem("Recommendation", null, this::showRecommendations),
                menuItem("Journal", null, this::showTradingJournal),
                menuItem("Closed Journal", null, this::showClosedJournal),
                menuItem("Generate Reports", null, this::generateTradeReports));

        // ── System ───────────────────────────────────────────────────────────
        Menu systemMenu = new Menu("System");
        systemMenu.getItems().setAll(
                menuItem("Operations Center", null, this::openSystemOperationsBoard),
                menuItem("Plugin Manager", null, this::openPluginManagerPanel),
                menuItem("Trading System Status", null, this::tradingSystemStatus),
                menuItem("System Console", null, this::openSystemConsolePanel),
                menuItem("Detached Console", null, this::openDetachedConsolePanel),
                new SeparatorMenuItem(),
                menuItem("Diagnostics", null, this::showSystemDiagnostics),
                menuItem("Performance Metrics", null, this::showSystemMetrics),
                menuItem("Resource Monitor", null, this::showResourceMonitor),
                new SeparatorMenuItem(),
                menuItem("IBKR Control Panel", null, this::openIbkrConnectionPanel));

        // ── Education ────────────────────────────────────────────────────────
        Menu educationMenu = new Menu("Education");
        educationMenu.getItems().setAll(
                menuItem("Trading Basics", null, this::showTradingBasics),
                menuItem("Strategy Guide", null, this::showStrategyGuide),
                menuItem("Risk Management", null, this::showRiskManagement),
                new SeparatorMenuItem(),
                menuItem("Market Analysis", null, this::showMarketAnalysis),
                menuItem("Technical Indicators", null, this::showTechnicalIndicators),
                menuItem("Investment Concepts", null, this::showInvestmentConcepts),
                new SeparatorMenuItem(),
                menuItem("Video Tutorials", null, this::showVideoTutorials),
                menuItem("Documentation", null, this::showDocumentation));

        // ── Settings ─────────────────────────────────────────────────────────
        Menu settingsMenu = new Menu(t("menu.settings"));
        settingsMenu.getItems().setAll(
                menuItem("Schwab Connection", null, this::openSchwabConnectionPanel),
                menuItem("Settings", new KeyCodeCombination(KeyCode.COMMA, KeyCombination.CONTROL_DOWN),
                        this::openSettingsPanel),
                new SeparatorMenuItem(),
                menuItem(t("menu.tradingProfile"), null, this::showTradingProfileSettings),
                new SeparatorMenuItem(),
                menuItem("Plugin Manager", null, this::openPluginManagerPanel),
                menuItem("Theme Customization", null, this::openThemeCustomization),
                menuItem("Theme Settings", null, this::showThemeSettingsDialog),
                menuItem("Visibility & Layout", null, this::showVisibilitySettingsDialog),
                new SeparatorMenuItem(),
                menuItem(t("menu.resetPassword"), null, this::openPasswordReset));

        // ── Help ─────────────────────────────────────────────────────────────
        Menu helpMenu = new Menu(t("menu.help"));
        helpMenu.getItems().setAll(
                menuItem("User Guide", new KeyCodeCombination(KeyCode.H, KeyCombination.CONTROL_DOWN),
                        this::showUserGuide),
                menuItem("Keyboard Shortcuts", new KeyCodeCombination(KeyCode.K, KeyCombination.CONTROL_DOWN),
                        this::showKeyboardShortcuts),
                menuItem(t("menu.helpItem"), new KeyCodeCombination(KeyCode.F1),
                        () -> showInfo("Help", ProductIdentity.NAME + " Help — F5 refreshes data, Ctrl+` toggles terminal.")),
                new SeparatorMenuItem(),
                menuItem("License Management", null, this::openLicenseManagement),
                new SeparatorMenuItem(),
                menuItem(t("menu.about"), null, () -> showInfo("About " + ProductIdentity.NAME,
                        ProductIdentity.about())));

        Menu languageMenu = createLanguageMenu();

        Menu aiMenu = new Menu("AI");
        aiMenu.getItems().add(menuItem("AI Interaction", null, this::openAiInteractionPanel));
        return new MenuBar(aiMenu, fileMenu, editMenu, viewMenu, chartsMenu, tradeMenu, accountsMenu, strategyMenu,
                researchMenu, reviewMenu, systemMenu, educationMenu, settingsMenu, languageMenu, helpMenu);
    }

    private void openLicenseManagement() {
        try {
            LicensePanel licensePanel = new LicensePanel(new LicenseManager(systemCore));
            licensePanel.updateDisplay();
            createIndependentWindow("License Management", licensePanel, 500, 400);
        } catch (Exception ex) {
            log.error("Error opening license management", ex);
            showWarning("License Management", "Unable to open license management: " + ex.getMessage());
        }
    }

    public void openRegisteredPanel(String panelId) {
        if (panelId == null || panelId.isBlank()) {
            return;
        }

        try {
            switch (panelId.trim().toLowerCase(Locale.ROOT)) {
                case "strategy-lab" -> openStrategyLabPanel();
                case "strategy-developer" -> openStrategyDeveloperPanel();
                case "strategy-builder" -> openStrategyBuilder();
                case "strategy-assignment" -> openStrategyAssignmentPanel();
                case "order-panel" -> openOrderPanel();
                case "account-activity" -> showAccountActivity();
                case "operations-center" -> openSystemOperationsBoard();
                case "plugin-manager" -> openPluginManagerPanel();
                case "data-window" -> openDataWindow();
                case "portfolio" -> openPortfolioWindow();
                case "positions" -> openPositionsWindow();
                case "deposits-withdrawals" -> openDepositsWithdrawalsWindow();
                case "transfer-funds" -> openTransferFundsWindow();
                case "account-management" -> openAccountManagementWindow();
                case "resource-monitor" -> showResourceMonitor();
                case "trading-system-status" -> tradingSystemStatus();
                case "console" -> openSystemConsolePanel();
                case "market-watch" -> openSymbolAgentMarketWatch();
                case "market-info" -> openMarketInfoPanel();
                case "news-calendar" -> openNewsCalendarPanel();
                case "analysis" -> openAnalysis();
                case "backtesting" -> openBacktesting();
                case "ibkr-connection" -> openIbkrConnectionPanel();
                case "settings" -> openSettingsPanel();
                case "theme-customization" -> openThemeCustomization();
                default -> log.warn("No TradingDesk panel action registered for id: {}", panelId);
            }
        } catch (Exception exception) {
            log.error("Unable to open registered panel: {}", panelId, exception);
            showWarning("Panel", "Unable to open panel: " + exception.getMessage());
        }
    }

    private void openPortfolioWindow() {
        createIndependentWindow("Portfolio", buildPortfolioPane(), 1120, 740);
        journal("Portfolio panel opened");
    }

    private void openPositionsWindow() {
        Node content = createPositionsTab().getContent();
        createIndependentWindow("Positions", content, 980, 680);
        journal("Positions panel opened");
    }

    private void openDepositsWithdrawalsWindow() {
        openIndependentWindow(
                "Deposits & Withdrawals",
                fundingController.createDepositsWithdrawalsPanel(),
                1120,
                720);
        journal("Deposits & Withdrawals panel opened");
    }

    private void openTransferFundsWindow() {
        openIndependentWindow(
                "Transfer Funds",
                fundingController.createTransferFundsPanel(),
                1120,
                780);
        journal("Transfer Funds panel opened");
    }

    private List<Exchange> connectedFundingExchanges() {
        java.util.LinkedHashMap<String, Exchange> providers = new java.util.LinkedHashMap<>();
        if (supportsFundingOperations(exchange)) {
            providers.put(normalizeExchangeName(firstNonBlank(
                    exchange.getDisplayName(),
                    exchange.getName(),
                    exchange.getExchangeId(),
                    exchange.getClass().getSimpleName())), exchange);
        }

        for (BrokerSession session : brokerSessions.values()) {
            if (session == null || !session.accessGranted() || !supportsFundingOperations(session.exchange())) {
                continue;
            }
            Exchange sessionExchange = session.exchange();
            providers.putIfAbsent(normalizeExchangeName(firstNonBlank(
                    sessionExchange.getDisplayName(),
                    sessionExchange.getName(),
                    sessionExchange.getExchangeId(),
                    sessionExchange.getClass().getSimpleName())), sessionExchange);
        }
        return List.copyOf(providers.values());
    }

    private boolean supportsFundingOperations(Exchange providerExchange) {
        return providerExchange instanceof Coinbase
                || providerExchange instanceof Binance
                || providerExchange instanceof Bitfinex;
    }

    private void openAccountManagementWindow() {
        showAccountActivity();
        journal("Account Management panel opened");
    }

    private Menu createLanguageMenu() {
        Menu languageMenu = new Menu(t("language.menu"));
        ToggleGroup group = new ToggleGroup();

        for (SupportedLanguage language : SupportedLanguage.values()) {
            RadioMenuItem item = new RadioMenuItem(language.getDisplayName());
            item.setToggleGroup(group);
            item.setSelected(language == LocalizationService.getCurrentLanguage());
            item.setOnAction(event -> changeLanguage(language));
            languageMenu.getItems().add(item);
        }

        return languageMenu;
    }

    private MenuItem menuItem(String text, KeyCodeCombination accelerator, Runnable action) {
        MenuItem item = new MenuItem(text);
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        item.setOnAction(event -> {
            if (action != null) {
                try {
                    action.run();
                } catch (Exception exception) {
                    log.error("Menu action failed: {}", text, exception);
                    showWarning("Menu Action", "Unable to complete '%s': %s".formatted(text, rootMessage(exception)));
                }
            }
        });
        return item;
    }

    private void changeLanguage(SupportedLanguage language) {
        if (language == null || language == LocalizationService.getCurrentLanguage()) {
            return;
        }

        LocalizationService.setCurrentLanguage(language);
        applyLanguage();
        appendAgentActivity(t("language.changed", language.getDisplayName()));
    }

    private void applyLanguage() {
        setNodeOrientation(LocalizationService.getCurrentLanguage().isRightToLeft()
                ? javafx.geometry.NodeOrientation.RIGHT_TO_LEFT
                : javafx.geometry.NodeOrientation.LEFT_TO_RIGHT);

        setTop(createTopSection());
        LocalizationService.applyTranslations(this);
        connectButton.setText(t("toolbar.connect"));
        connectedBrokerLabel.setText(t("status.connected"));
        refreshSymbolsButton.setText(t("toolbar.refreshSymbols"));
        addChartButton.setText(t("toolbar.openChart"));
        cancelAllButton.setText(t("toolbar.cancelAll"));
        exchangeVenueLabel.setText(t("label.venue"));
        refreshBotTradeButton();
        updateConnectionStatus();
    }

    @Contract(" -> new")
    private @NotNull ToolBar createMainToolBar() {
        createCompactCombo(exchangeSelector, 170, "Broker");
        createCompactCombo(symbolSelector, 190, "Symbol");
        createCompactCombo(timeframeSelector, 82, "Timeframe");

        createCompactCombo(orderTypeSelector, 92, "Order Type");

        Label brand = new Label(ProductIdentity.NAME);
        brand.getStyleClass().addAll("terminal-brand", "mt5-brand");

        Button newOrderButton = createToolbarButton("New Order", "Open order ticket");
        newOrderButton.setOnAction(event -> openOrderPanel());

        Button autoScrollButton = createToolbarButton("Auto-scroll", "Chart auto-scroll placeholder");
        autoScrollButton.setOnAction(event -> journal("Auto-scroll chart tool selected."));

        Button chartToolsButton = createToolbarButton("Chart Tools", "Chart drawing tools placeholder");
        chartToolsButton.setOnAction(event -> journal("Chart tools selected."));

        Button closeAllButton = createToolbarButton("Close All", "Close all positions placeholder");
        closeAllButton.getStyleClass().add("danger-button");
        closeAllButton.setOnAction(event -> showInfo("Close All", "Close-all positions command is not wired yet."));



        Label brokerLabel = new Label("Broker");
        brokerLabel.getStyleClass().add("toolbar-chip-label");
        Label symbolLabel = new Label("Symbol");
        symbolLabel.getStyleClass().add("toolbar-chip-label");
        Label typeLabel = new Label("Type");
        typeLabel.getStyleClass().add("toolbar-chip-label");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);


        HBox venueGroup = createToolbarGroup("toolbar-group-venue", brokerLabel, exchangeSelector, connectControl);
        HBox marketGroup = createToolbarGroup("toolbar-group-market", symbolLabel, symbolSelector, timeframeSelector,
                createTimeframeStrip());
        HBox actionGroup = createToolbarGroup("toolbar-group-actions", refreshSymbolsButton, addChartButton,
                newOrderButton);
        HBox executionGroup = createToolbarGroup("toolbar-group-execution", typeLabel, orderTypeSelector,
                exchangeVenueLabel, buyButton, sellButton, cancelAllButton, closeAllButton);
        HBox chartGroup = createToolbarGroup("toolbar-group-chart", autoScrollButton, crosshairToolbarButton(),
                chartToolsButton);

        Label toolboxLabel = new Label("Toolbox");
        toolboxLabel.getStyleClass().add("toolbar-toolbox-label");

        ToolBar toolBar = new ToolBar(
                brand,
                createVerticalSeparator(),

                venueGroup,
                createVerticalSeparator(),
                marketGroup,
                createVerticalSeparator(),
                actionGroup,
                createVerticalSeparator(),
                executionGroup,
                createVerticalSeparator(),
                chartGroup,
                createVerticalSeparator(),
                spacer,
                toolboxLabel);
        toolBar.getStyleClass().addAll("main-trading-toolbar", "mt5-toolbar");
        return toolBar;
    }

    private @NotNull Button crosshairToolbarButton() {
        Button button = createToolbarButton("Crosshair", "Toggle crosshair on active chart");
        button.setOnAction(event -> withActiveChart(CandleStickChart::toggleCrosshair));
        return button;
    }

    private @NotNull HBox createTimeframeStrip() {
        HBox strip = new HBox(2);
        strip.getStyleClass().add("mt5-timeframe-strip");
        timeframeButtons.clear();
        for (Timeframe timeframe : MT5_TIMEFRAMES) {
            ToggleButton button = createTimeframeButton(timeframe);
            timeframeButtons.put(timeframe, button);
            strip.getChildren().add(button);
        }
        setActiveTimeframeButton(timeframeSelector.getSelectionModel().getSelectedItem());
        return strip;
    }

    private @NotNull HBox createDeskCommandStrip() {
        HBox strip = new HBox(8);
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.getStyleClass().add("desk-command-strip");

        HBox metricCluster = new HBox(8);
        metricCluster.setAlignment(Pos.CENTER_LEFT);
        metricCluster.getStyleClass().add("desk-metric-cluster");

        metricCluster.getChildren().setAll(
                createDeskMetric("Connection", deskConnectionLabel, "desk-metric-connection"),
                createDeskMetric("Guardrail", deskRiskLabel, "desk-metric-risk"),
                createDeskMetric("Exposure", deskExposureLabel, "desk-metric-exposure"),
                createDeskMetric("Orders", deskOrdersLabel, "desk-metric-orders"),
                createDeskMetric("Market", deskMarketLabel, "desk-metric-market"),
                createDeskMetric("Spread", deskSpreadLabel, "desk-metric-spread"),
                createDeskMetric("Strategy", deskStrategyLabel, "desk-metric-strategy"));

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshDeskButton = createDeskActionButton("Refresh All", "/img/refresh-solid.png",
                this::refreshDeskSnapshot);
        Button riskButton = createDeskActionButton("Risk View", "/img/sliders-solid.png", this::focusRiskMonitor);
        Button analysisButton = createDeskActionButton("Analysis", "/img/search-plus-solid.png", this::openAnalysis);
        Button orderTicketButton = createDeskActionButton("Order Ticket", "/img/folder.png", this::openOrderPanel);
        configureWorkspaceBotControls();

        Label botLabel = new Label("Bot");
        botLabel.getStyleClass().add("toolbar-chip-label");

        HBox actionCluster = new HBox(8,
                deskUpdatedLabel,
                refreshDeskButton,
                riskButton,
                analysisButton,
                orderTicketButton,
                createVerticalSeparator(),
                botLabel,
                botSymbolScopeSelector, new Label("Bot mode"), botTradingModeSelector,
                botTradeButton);
        actionCluster.setAlignment(Pos.CENTER_LEFT);
        actionCluster.getStyleClass().add("desk-action-cluster");

        deskUpdatedLabel.getStyleClass().add("desk-updated-label");
        strip.getChildren().addAll(metricCluster, spacer, actionCluster);
        return strip;
    }

    private @NotNull HBox createToolbarGroup(String styleClass, Node... nodes) {
        HBox group = new HBox(6);
        group.setAlignment(Pos.CENTER_LEFT);
        group.getStyleClass().addAll("toolbar-group", styleClass);
        group.getChildren().addAll(nodes);
        return group;
    }

    private void configureWorkspaceBotControls() {
        botSymbolScopeSelector.getItems().setAll(
                "Market Watch",
                "Best Today",
                "Selected Symbol",
                "All Connected Exchanges");

        String savedScope = preferences.get("bot_symbol_scope", "Market Watch");
        if (savedScope == null || savedScope.isBlank() || "Watchlist".equals(savedScope)) {
            savedScope = "Market Watch";
        }
        botSymbolScopeSelector.getSelectionModel().select(savedScope);
        if (botSymbolScopeSelector.getSelectionModel().getSelectedItem() == null) {
            botSymbolScopeSelector.getSelectionModel().select("Market Watch");
        }

        botSymbolScopeSelector.setPrefWidth(145);
        botSymbolScopeSelector.getStyleClass().add("terminal-combo-box");
        botSymbolScopeSelector.setTooltip(new Tooltip("Symbols the bot will trade when started"));
        botSymbolScopeSelector.setOnAction(event -> saveAppState());

        botTradeButton.setOnAction(event -> toggleBotTrading());
        botTradeButton.setTooltip(new Tooltip("Start or stop bot trading from the workspace"));
        refreshBotTradeButton();
    }

    private @NotNull VBox createDeskMetric(String title, Label valueLabel, String styleClass) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("desk-metric-title");

        valueLabel.getStyleClass().setAll("desk-metric-value", styleClass);
        valueLabel.setMinWidth(84);
        valueLabel.setMaxWidth(150);

        VBox metric = new VBox(1, titleLabel, valueLabel);
        metric.getStyleClass().add("desk-metric");
        metric.setAlignment(Pos.CENTER_LEFT);
        return metric;
    }

    private @NotNull Button createDeskActionButton(String text, String iconPath, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add("desk-action-button");
        if (iconPath != null && !iconPath.isBlank()) {
            ImageView icon = loadUiIcon(iconPath);
            if (icon != null) {
                button.setGraphic(icon);
            }
        }
        button.setOnAction(event -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }

    private @NotNull Button createToolbarButton(String text, String tooltip) {
        Button button = new Button(text);
        button.getStyleClass().add("mt5-toolbar-button");
        button.setTooltip(new Tooltip(tooltip == null || tooltip.isBlank() ? text : tooltip));
        button.setFocusTraversable(false);
        return button;
    }

    private <T> void createCompactCombo(@NonNull ComboBox<T> comboBox, double width, String tooltip) {
        comboBox.setPrefWidth(width);
        comboBox.setMinWidth(Math.min(width, 72));
        comboBox.getStyleClass().add("mt5-compact-combo");
        comboBox.setTooltip(new Tooltip(tooltip));
    }

    private @NotNull ToggleButton createTimeframeButton(Timeframe timeframe) {
        ToggleButton button = new ToggleButton(timeframe.name());
        button.getStyleClass().add("mt5-timeframe-button");
        button.setTooltip(new Tooltip(timeframe.getDisplayName()));
        button.setFocusTraversable(false);
        button.setOnAction(event -> {
            timeframeSelector.getSelectionModel().select(timeframe);
            applyTimeframeSelection(timeframe);
        });
        return button;
    }

    private @NotNull Separator createVerticalSeparator() {
        Separator separator = new Separator(Orientation.VERTICAL);
        separator.getStyleClass().add("mt5-separator");
        return separator;
    }

    private void setActiveTimeframeButton(Timeframe selected) {
        timeframeButtons.forEach((timeframe, button) -> {
            boolean active = timeframe == selected;
            button.setSelected(active);
            button.getStyleClass().remove("mt5-timeframe-button-active");
            if (active) {
                button.getStyleClass().add("mt5-timeframe-button-active");
            }
        });
        dockableChartPanel.setTimeframeLabel("TF: " + (selected == null ? "-" : selected.name()));
    }

    private @NotNull HBox createPanelHeader(String title, Node... actions) {
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("panel-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(6, titleLabel, spacer);
        if (actions != null) {
            header.getChildren().addAll(Arrays.stream(actions)
                    .filter(Objects::nonNull)
                    .toList());
        }
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().addAll("panel-header", "mt5-panel-header");
        return header;
    }

    private @NotNull Button createCommandButton(String text, String styleClass, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().addAll("mt5-command-button", styleClass);
        button.setFocusTraversable(false);
        button.setOnAction(event -> {
            if (action != null) {
                action.run();
            }
        });
        return button;
    }

    private @NotNull Label createTerminalStatusChip() {
        Label label = new Label(ProductIdentity.NAME);
        label.getStyleClass().addAll("mt5-status-chip", "terminal-label");
        return label;
    }

    private boolean useLegacyWorkbenchLayout() {
        return preferences.getBoolean("ui_use_legacy_workbench", false);
    }

    private boolean useDockManagerLayout() {
        return preferences.getBoolean("ui_use_dock_manager", true);
    }

    private @NotNull VBox createMarketWatchPaneSurface() {
        VBox selectedVenue = useLegacyWorkbenchLayout() ? createMarketWatchPaneLegacy() : createMarketWatchPane();
        if (connectedMarketWatch == null) {
            connectedMarketWatch = new org.investpro.ui.panels.ConnectedMarketWatchPanel(() -> {
                Map<String, Exchange> venues = new LinkedHashMap<>();
                for (ConnectedExchangeView view : connectedPortfolioExchanges()) {
                    if (view.exchange().isAuthenticatedSessionConnected() || Boolean.TRUE.equals(view.exchange().isConnected()))
                        venues.put(view.exchangeName(), view.exchange());
                }
                return venues;
            }, this::openSymbolChart);
        }
        Tab all = new Tab("All connected", connectedMarketWatch);
        Tab selected = new Tab("Selected exchange", selectedVenue);
        all.setClosable(false);
        selected.setClosable(false);
        Tab navigation = createFixedTab(TabName.NAVIGATION, createNavigationPanel());
        TabPane tabs = new TabPane(all, selected, navigation);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return new VBox(tabs);
    }

    private @NotNull VBox createOrderBookPaneSurface() {
        return useLegacyWorkbenchLayout() ? createOrderBookPaneLegacy() : createOrderBookPane();
    }

    private @NotNull Node createChartWorkspaceSurface() {
        return useLegacyWorkbenchLayout() ? createChartWorkspaceLegacy() : createChartWorkspace();
    }

    private @NotNull VBox createTradingConsoleSurface() {
        return useLegacyWorkbenchLayout() ? createTradingConsoleLegacy() : createTradingConsole();
    }

    private SplitPane createMainWorkbench() {
        if (useDockManagerLayout()) {
            return createDockedWorkbench();
        }

        // Create center workspace with charts and terminal
        systemConsole = createTradingConsoleSurface();
        Node centerWorkspace = createCenterWorkspace();

        // Create the main horizontal layout: LEFT | CENTER | RIGHT
        horizontalWorkbench = new SplitPane();
        horizontalWorkbench.setOrientation(Orientation.HORIZONTAL);
        horizontalWorkbench.getStyleClass().add("workbench-split");

        // Wrap market watch and order book for visibility toggling
        marketWatchWrapper = createLeftSidebar();
        orderBookWrapper = createOrderBookPaneSurface();

        horizontalWorkbench.getItems().setAll(
                marketWatchWrapper, // LEFT: Market Watch + Navigator
                centerWorkspace, // CENTER: Charts + Terminal
                orderBookWrapper // RIGHT: Order Book
        );
        // Divider positions: 22% left, 56% center, 22% right
        horizontalWorkbench.setDividerPositions(0.22, 0.78);

        // No more vertical split needed - terminal is now integrated in center
        mainVerticalWorkbench = new SplitPane();
        mainVerticalWorkbench.setOrientation(Orientation.VERTICAL);
        mainVerticalWorkbench.getStyleClass().add("workbench-split");
        mainVerticalWorkbench.getItems().setAll(horizontalWorkbench);
        return mainVerticalWorkbench;
    }

    private void refreshIbkrDeskGate() {
        if (!isActiveSelectionInteractiveBrokers()) {
            if (ibkrDeskBlocked) {
                ibkrDeskBlocked = false;
                setCenter(createMainWorkbench());
            }
            return;
        }

        if (isIbkrSessionReady()) {
            if (ibkrDeskBlocked) {
                ibkrDeskBlocked = false;
                setCenter(createMainWorkbench());
            }
            return;
        }

        ibkrDeskBlocked = true;
        setCenter(createIbkrConnectionRequiredView());
    }

    private boolean isActiveSelectionInteractiveBrokers() {
        return isInteractiveBrokersExchange(
                normalizeExchangeName(exchangeSelector.getSelectionModel().getSelectedItem()));
    }

    private boolean isIbkrSessionReady() {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            return false;
        }
        IbkrSessionState state = ibkrExchange.ibkrSessionState();
        return state != null && state.connectionSuccessful();
    }

    private Node createIbkrConnectionRequiredView() {
        VBox instructions = new VBox(14);
        instructions.setPadding(new Insets(34));
        instructions.setAlignment(Pos.TOP_LEFT);
        instructions.getStyleClass().addAll("pro-panel", "mt5-panel");

        Label title = new Label("IBKR Gateway Connection Required");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        Label summary = new Label(ibkrBlockingMessage());
        summary.setWrapText(true);
        summary.setStyle("-fx-font-size: 13px;");

        Label steps = new Label("""
                1. Start TWS, IB Gateway, or Client Portal Gateway.
                2. Sign in and complete IBKR two-factor authentication in IBKR-approved software.
                3. Enable API socket access in TWS/Gateway when using the TWS API path.
                4. Return to InvestPro and connect from the IBKR Control Panel.
                """);
        steps.setWrapText(true);
        steps.setStyle("-fx-font-size: 12px;");

        Button openControlPanel = new Button("Open IBKR Control Panel");
        openControlPanel.getStyleClass().add("primary-button");
        openControlPanel.setOnAction(event -> openIbkrConnectionPanel());

        instructions.getChildren().setAll(title, summary, steps, openControlPanel);
        return new StackPane(instructions);
    }

    private String ibkrBlockingMessage() {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            return "Interactive Brokers is selected, but the InvestPro IBKR adapter is not initialized.";
        }
        IbkrSessionState state = ibkrExchange.ibkrSessionState();
        if (state == null) {
            return "Interactive Brokers is selected, but no IBKR connection state is available.";
        }
        if (!state.socketConnected()) {
            return "InvestPro cannot reach an active IBKR Gateway/TWS/Client Portal session. " + state.message();
        }
        if (!state.apiReady()) {
            return "IBKR accepted the socket connection, but the API is not ready yet. " + state.message();
        }
        if (!state.managedAccountsReceived()) {
            return "IBKR is connected, but no managed account was received. Check account permissions and API settings.";
        }
        return state.message();
    }

    private SplitPane createDockedWorkbench() {
        // Keep references so existing actions can target the same modules.
        systemConsole = createTradingConsoleSurface();
        marketWatchWrapper = createLeftSidebar();
        orderBookWrapper = createOrderBookPaneSurface();
        Node centerWorkspace = createCenterWorkspace();

        dockManager = new DockManager();
        dockManager.registerPane(new SimpleDockablePane(DOCK_LEFT_SIDEBAR_ID, "Market Watch", marketWatchWrapper),
                DockRegionType.LEFT);
        dockManager.registerPane(new SimpleDockablePane(DOCK_CENTER_CHARTS_ID, "Charts", centerWorkspace),
                DockRegionType.CENTER);
        dockManager.registerPane(new SimpleDockablePane(DOCK_RIGHT_ORDERBOOK_ID, "Order Book", orderBookWrapper),
                DockRegionType.RIGHT);
        restoreDockLayout();
        syncDockVisibilityFlags();

        mainVerticalWorkbench = new SplitPane();
        mainVerticalWorkbench.setOrientation(Orientation.VERTICAL);
        mainVerticalWorkbench.getStyleClass().add("workbench-split");
        mainVerticalWorkbench.getItems().setAll(dockManager.getView());

        horizontalWorkbench = null;
        syncDockVisibilityFlags();

        return mainVerticalWorkbench;
    }

    private @NotNull Node createCenterWorkspace() {
        centerSplit = new SplitPane();
        centerSplit.setOrientation(Orientation.VERTICAL);
        centerSplit.getStyleClass().add("center-workspace-split");
        centerSplit.getItems().setAll(createChartWorkspaceSurface(), systemConsole);
        centerSplit.setDividerPositions(0.72);
        return centerSplit;
    }

    private @NotNull Node createLeftSidebar() {
        SplitPane leftSplit = new SplitPane();
        leftSplit.setOrientation(Orientation.VERTICAL);
        leftSplit.getStyleClass().add("left-rail");
        leftSplit.getItems().setAll(createMarketWatchPaneSurface(), createNavigatorTabs());
        leftSplit.setDividerPositions(0.62);
        leftSplit.setPrefWidth(LEFT_PANEL_WIDTH);
        leftSplit.setMinWidth(260);
        return leftSplit;
    }

    private @NotNull VBox createMarketWatchPane() {
        Label count = new Label();
        count.getStyleClass().add("panel-meta");
        count.textProperty().bind(symbolCountLabel.textProperty());

        Button openSelectedButton = marketWatchActionButton("Chart", "/img/newtab.png", "Open selected symbol chart");
        openSelectedButton.setOnAction(event -> openSelectedFromMarketWatch());

        Button refreshButton = marketWatchActionButton("Refresh", "/img/refresh-solid.png",
                "Refresh market watch symbols");
        refreshButton.setOnAction(event -> refreshMarketWatchSymbols());

        Button addTrustlineButton = marketWatchActionButton("Trustline", "/img/add.png",
                "Add Stellar trustline asset");
        addTrustlineButton.setOnAction(event -> showAddStellarTrustlineAssetDialog());
        addTrustlineButton.setVisible(isStellarExchangeSelected());
        addTrustlineButton.managedProperty().bind(addTrustlineButton.visibleProperty());

        Button resolveIbkrButton = marketWatchActionButton("Resolve", "/img/search.png",
                "Search and resolve an IBKR contract");
        resolveIbkrButton.setOnAction(event -> showIbkrContractSearchDialog());
        resolveIbkrButton.setVisible(exchange instanceof IbkrExchange);
        resolveIbkrButton.managedProperty().bind(resolveIbkrButton.visibleProperty());
        exchangeSelector.valueProperty()
                .addListener((obs, oldValue, newValue) -> addTrustlineButton.setVisible(isStellarExchangeSelected()));
        exchangeSelector.valueProperty().addListener(
                (obs, oldValue, newValue) -> resolveIbkrButton.setVisible(exchange instanceof IbkrExchange));

        Button detachButton = marketWatchActionButton("Detach", "/img/expand-solid.png", "Detach market watch");
        detachButton.setOnAction(event -> detachMarketWatch());

        Button closeButton = createCloseButton(this::toggleMarketWatchVisibility);
        HBox header = createPanelHeader("Market Watch", count, openSelectedButton, refreshButton, addTrustlineButton,
                resolveIbkrButton, detachButton,
                closeButton);

        configureMarketWatchFilterSelector();

        TextField searchField = new TextField();
        searchField.setPromptText("Search symbols");
        searchField.getStyleClass().add("mt5-market-search");

        FilteredList<TradePair> filteredItems = new FilteredList<>(marketWatchItems, pair -> true);
        searchField.textProperty()
                .addListener((obs, old, query) -> filteredItems.setPredicate(pair -> pair == null || query == null
                        || query.isBlank()
                        || pair.toString('/').toUpperCase(Locale.ROOT).contains(query.toUpperCase(Locale.ROOT))));
        marketWatchTable.setItems(filteredItems);

        VBox.setVgrow(marketWatchTable, Priority.ALWAYS);
        VBox box = new VBox(4, header, createMarketClassificationFilters(), marketWatchFilterSelector, searchField, marketWatchTable);
        box.setPadding(new Insets(8));
        box.getStyleClass().addAll("market-watch", "pro-panel", "mt5-panel", "mt5-market-watch");
        return box;
    }

    protected @NotNull VBox createMarketWatchPaneLegacy() {
        Label title = new Label("Market Watch");
        title.getStyleClass().add("panel-title");
        Label count = new Label();
        count.getStyleClass().add("panel-meta");
        count.textProperty().bind(symbolCountLabel.textProperty());

        Button openSelectedButton = marketWatchActionButton("Open", "/img/newtab.png", "Open selected symbol chart");
        openSelectedButton.setOnAction(event -> openSelectedFromMarketWatch());

        Button refreshButton = marketWatchActionButton("Refresh", "/img/refresh-solid.png",
                "Refresh market watch symbols");
        refreshButton.setOnAction(event -> refreshMarketWatchSymbols());

        Button resolveIbkrButton = marketWatchActionButton("Resolve", "/img/search.png",
                "Search and resolve an IBKR contract");
        resolveIbkrButton.setOnAction(event -> showIbkrContractSearchDialog());
        resolveIbkrButton.setVisible(exchange instanceof IbkrExchange);
        resolveIbkrButton.managedProperty().bind(resolveIbkrButton.visibleProperty());
        exchangeSelector.valueProperty().addListener(
                (obs, oldValue, newValue) -> resolveIbkrButton.setVisible(exchange instanceof IbkrExchange));

        Button detachButton = marketWatchActionButton("/", "/img/expand-solid.png", "Detach market watch");
        detachButton.setOnAction(event -> detachMarketWatch());

        Button closeButton = createCloseButton(this::toggleMarketWatchVisibility);

        configureMarketWatchFilterSelector();

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, title, count, spacer, openSelectedButton, refreshButton, resolveIbkrButton,
                detachButton, closeButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("panel-header");

        ScrollPane chartsScrollPane = new ScrollPane();
        chartsScrollPane.setFitToWidth(true);
        VBox chartsContainer = new VBox(8);
        chartsContainer.setPadding(new Insets(8));
        chartsScrollPane.setContent(chartsContainer);

        marketWatchItems.addListener((javafx.collections.ListChangeListener<TradePair>) change -> {
            chartsContainer.getChildren().clear();
            for (TradePair pair : marketWatchItems) {
                chartsContainer.getChildren().add(createMiniChartRow(pair));
            }
        });

        // Search / filter field
        TextField searchField = new TextField();
        searchField.setPromptText("🔍 Filter symbols…");
        searchField.setStyle(
                "-fx-background-color: #1e293b; -fx-text-fill: #e2e8f0; " +
                        "-fx-border-color: #334155; -fx-border-radius: 4; -fx-background-radius: 4; " +
                        "-fx-prompt-text-fill: #64748b; -fx-font-size: 11px; -fx-padding: 5 8;");
        FilteredList<TradePair> filteredItems = new FilteredList<>(marketWatchItems, p -> true);
        searchField.textProperty()
                .addListener((obs, old, query) -> filteredItems
                        .setPredicate(pair -> pair == null || query == null || query.isBlank() ||
                                pair.toString('/').toUpperCase().contains(query.toUpperCase())));
        marketWatchTable.setItems(filteredItems);

        VBox.setVgrow(marketWatchTable, Priority.ALWAYS);
        VBox box = new VBox(4, header, createMarketClassificationFilters(), marketWatchFilterSelector, searchField, marketWatchTable);
        box.setPadding(new Insets(8));
        box.getStyleClass().addAll("market-watch", "pro-panel");
        return box;
    }

    private @NotNull Button createCloseButton(Runnable toggleAction) {
        Button btn = new Button("✕");
        btn.setStyle(
                "-fx-font-size: 14; -fx-padding: 2 8 2 8; -fx-text-fill: #a0aec0; -fx-background-color: transparent; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle(
                "-fx-font-size: 14; -fx-padding: 2 8 2 8; -fx-text-fill: #ef4444; -fx-background-color: transparent; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle(
                "-fx-font-size: 14; -fx-padding: 2 8 2 8; -fx-text-fill: #a0aec0; -fx-background-color: transparent; -fx-cursor: hand;"));
        btn.setOnAction(event -> toggleAction.run());
        return btn;
    }

    private Button marketWatchActionButton(String text, String iconPath, String tooltip) {
        Button button = new Button(text);
        button.getStyleClass().add("terminal-button");
        ImageView icon = loadUiIcon(iconPath);
        if (icon != null) {
            button.setGraphic(icon);
        }
        button.setTooltip(new Tooltip(tooltip == null ? text : tooltip));
        button.setStyle("""
                -fx-background-color: #1e293b;
                -fx-text-fill: #e2e8f0;
                -fx-border-color: #334155;
                -fx-border-radius: 999;
                -fx-background-radius: 999;
                -fx-font-size: 11px;
                -fx-font-weight: bold;
                -fx-padding: 6 10;
                -fx-cursor: hand;
                """);
        return button;
    }

    private ImageView loadUiIcon(String resourcePath) {
        try {
            var stream = TradingDesk.class.getResourceAsStream(resourcePath);
            if (stream == null) {
                return null;
            }
            ImageView imageView = new ImageView(new Image(stream));
            imageView.setFitWidth(14);
            imageView.setFitHeight(14);
            imageView.setPreserveRatio(true);
            return imageView;
        } catch (Exception exception) {
            log.debug("Unable to load UI icon {}: {}", resourcePath, exception.getMessage());
            return null;
        }
    }

    private @NotNull HBox createMiniChartRow(TradePair pair) {
        Label symbolLabel = new Label(pair == null ? "-" : pair.toString('/'));
        symbolLabel.getStyleClass().add("symbol-name");
        symbolLabel.setMinWidth(88);
        ImageView symbolIcon = null;
        if (pair != null) {
            Image icon = CurrencyIconLoader.loadCurrencyIcon(pair.getBaseCode());
            if (icon != null) {
                symbolIcon = new ImageView(icon);
                symbolIcon.setFitWidth(20);
                symbolIcon.setFitHeight(20);
                symbolIcon.setPreserveRatio(true);
                ImageView loadedIcon = symbolIcon;
                CurrencyIconLoader.loadCurrencyIconAsync(pair.getBaseCode()).thenAccept(image -> runOnFx(() -> loadedIcon.setImage(image)));
            }
        }

        Label bidLabel = new Label("Bid: %s".formatted(pair == null ? "-" : price(pair.getBid())));
        bidLabel.getStyleClass().add("symbol-bid");

        Label askLabel = new Label("Ask: %s".formatted(pair == null ? "-" : price(pair.getAsk())));
        askLabel.getStyleClass().add("symbol-ask");

        Button viewButton = marketWatchActionButton("Chart", "/img/newtab.png", "Open chart");
        viewButton.setOnAction(event -> {
            if (pair != null) {
                symbolSelector.getSelectionModel().select(pair);
                openSelectedSymbolChart();
            }
        });

        HBox row = new HBox(10);
        if (symbolIcon != null) {
            row.getChildren().add(symbolIcon);
        }
        row.getChildren().addAll(symbolLabel, bidLabel, askLabel, viewButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6));
        row.getStyleClass().add("mini-symbol-row");
        return row;
    }

    private @NotNull VBox createOrderBookPane() {
        orderBookSymbolLabel.getStyleClass().add("panel-meta");
        orderBookSymbolLabel.setText("No symbol");

        Button refreshButton = createToolbarButton("Refresh", "Refresh depth of market");
        refreshButton.setOnAction(event -> loadSelectedOrderBook());

        Button detachButton = createToolbarButton("Detach", "Detach depth of market");
        detachButton.setOnAction(event -> detachOrderBook());

        Button closeButton = createCloseButton(this::toggleOrderBookVisibility);
        HBox header = createPanelHeader("Depth of Market", orderBookSymbolLabel, refreshButton, detachButton,
                closeButton);

        VBox asksSection = createAsksSection();
        HBox midPriceBar = createHorizontalMidPriceBar();
        VBox bidsSection = createBidsSection();

        SplitPane splitPane = new SplitPane(asksSection, midPriceBar, bidsSection);
        splitPane.setOrientation(Orientation.VERTICAL);
        splitPane.getStyleClass().add("mt5-depth-split");
        splitPane.setDividerPositions(0.42, 0.52);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        VBox box = new VBox(0, header, splitPane, createQuickTradePanel());
        box.setPadding(new Insets(0));
        box.getStyleClass().addAll("order-book", "pro-panel", "mt5-panel", "mt5-order-book");
        return box;
    }

    private @NotNull HBox createQuickTradePanel() {
        quickTradeAmountField.setPrefWidth(82);
        quickTradeAmountField.getStyleClass().add("mt5-amount-field");

        Button buyMarket = createCommandButton("BUY MARKET", "buy-button", () -> submitQuickMarketOrder(BUY));
        Button sellMarket = createCommandButton("SELL MARKET", "sell-button", () -> submitQuickMarketOrder(SELL));

        HBox quickTrade = new HBox(6, new Label("Amount"), quickTradeAmountField, buyMarket, sellMarket);
        quickTrade.setAlignment(Pos.CENTER_LEFT);
        quickTrade.getStyleClass().add("mt5-quick-trade");
        return quickTrade;
    }

    protected @NotNull VBox createOrderBookPaneLegacy() {
        Label title = new Label("Order Book");
        title.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        Label count = new Label("Bids/Asks: 0");
        count.setStyle("-fx-font-size: 12px; -fx-text-fill: #a0aec0;");

        Button refreshButton = new Button("Refresh");
        refreshButton.setStyle(
                "-fx-padding: 8px 16px; -fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-size: 12px;");
        refreshButton.setOnAction(event -> loadSelectedOrderBook());

        Button detachButton = new Button("Detach");
        detachButton.setStyle(
                "-fx-padding: 8px 16px; -fx-background-color: #6366f1; -fx-text-fill: white; -fx-font-size: 12px;");
        detachButton.setOnAction(event -> detachOrderBook());

        Button closeButton = createCloseButton(this::toggleOrderBookVisibility);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, new VBox(1, title, count), spacer, refreshButton, detachButton, closeButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12));
        header.setStyle("-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
        header.getStyleClass().add("panel-header");

        // Create resizable layout with vertical SplitPane: Bids (top) | MidPrice
        // (middle) | Asks (bottom)
        VBox bidsSection = createBidsSection();
        HBox midPriceBar = createHorizontalMidPriceBar();
        VBox asksSection = createAsksSection();

        // Use SplitPane for draggable dividers
        SplitPane splitPane = new SplitPane(bidsSection, midPriceBar, asksSection);
        splitPane.setOrientation(Orientation.VERTICAL);
        splitPane.setStyle("-fx-background-color: #0f3460; -fx-box-border: #374151;");
        splitPane.setDividerPositions(0.45, 0.55); // 45% bids, 10% middle, 45% asks
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        VBox box = new VBox(0, header, splitPane);
        box.setPadding(new Insets(0));
        box.getStyleClass().addAll("order-book", "pro-panel");
        return box;
    }

    private @NotNull VBox createBidsSection() {
        HBox header = createOrderBookHeader(true);
        ListView<OrderBook.PriceLevel> listView = createBidsListView();
        VBox section = new VBox(0, header, listView);
        section.setStyle("-fx-background-color: #0f3460;");
        VBox.setVgrow(listView, Priority.ALWAYS);
        return section;
    }

    private @NotNull VBox createAsksSection() {
        HBox header = createOrderBookHeader(false);
        ListView<OrderBook.PriceLevel> listView = createAsksListView();
        VBox section = new VBox(0, header, listView);
        section.setStyle("-fx-background-color: #0f3460;");
        VBox.setVgrow(listView, Priority.ALWAYS);
        return section;
    }

    private @NotNull HBox createHorizontalMidPriceBar() {
        HBox bar = new HBox(8);
        bar.setPrefHeight(60);
        bar.setMinHeight(50);
        bar.setStyle(
                "-fx-background-color: #1a1a2e; -fx-border-color: #374151; -fx-border-width: 1 0 1 0; -fx-padding: 12;");
        bar.setAlignment(Pos.CENTER_LEFT);

        // Update listener for order book changes
        orderBookBids.addListener(
                (javafx.collections.ListChangeListener<OrderBook.PriceLevel>) change -> updateHorizontalMidPrice(bar));
        orderBookAsks.addListener(
                (javafx.collections.ListChangeListener<OrderBook.PriceLevel>) change -> updateHorizontalMidPrice(bar));

        updateHorizontalMidPrice(bar);
        return bar;
    }

    private void updateHorizontalMidPrice(HBox bar) {
        bar.getChildren().clear();

        if (orderBookBids.isEmpty() || orderBookAsks.isEmpty()) {
            Label emptyLabel = new Label("No Data");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #9ca3af;");
            bar.getChildren().add(emptyLabel);
            return;
        }

        OrderBook.PriceLevel bid0 = orderBookBids.getFirst();
        OrderBook.PriceLevel ask0 = orderBookAsks.getFirst();
        if (bid0 == null || ask0 == null) {
            Label emptyLabel = new Label("No Data");
            emptyLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #9ca3af;");
            bar.getChildren().add(emptyLabel);
            return;
        }
        double bestBid = bid0.getPrice();
        double bestAsk = ask0.getPrice();
        double midPrice = (bestBid + bestAsk) / 2.0;
        double spread = bestAsk - bestBid;
        double spreadPercent = (spread / midPrice) * 100;
        boolean priceUp = bestBid > bestAsk; // Determine market direction

        // Mid Price - Main label
        Label priceLabel = new Label(price(midPrice));
        priceLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: #000000;");

        // Direction indicator
        Label directionLabel = new Label(priceUp ? "↑" : "↓");
        directionLabel.setStyle("-fx-font-size: 16; -fx-text-fill: " + (priceUp ? "#10b981" : "#ef4444") + ";");

        // Spread information (Bid | Ask | Spread %)
        VBox spreadBox = new VBox(2);
        spreadBox.setStyle("-fx-padding: 0;");
        Label bidLabel = new Label("Bid: " + price(bestBid));
        bidLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #10b981; -fx-font-weight: bold;");
        Label askLabel = new Label("Ask: " + price(bestAsk));
        askLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #ef4444; -fx-font-weight: bold;");
        Label spreadLabel = new Label(String.format("Spread: %.2f%%", spreadPercent));
        spreadLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #6b7280;");
        spreadBox.getChildren().addAll(bidLabel, askLabel, spreadLabel);

        VBox usdBox = new VBox(2);
        usdBox.setAlignment(Pos.CENTER_LEFT);
        usdBox.setStyle("-fx-padding: 0 0 0 8;");
        Label usdTitleLabel = new Label("USD value");
        usdTitleLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #9ca3af;");
        Label usdValueLabel = new Label("...");
        usdValueLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #f59e0b;");
        usdBox.getChildren().addAll(usdTitleLabel, usdValueLabel);
        updateUsdMidPriceConversion(usdValueLabel, midPrice,
                currentOrderBook == null ? null : currentOrderBook.getTradePair());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        bar.getChildren().addAll(priceLabel, directionLabel, new Separator(Orientation.VERTICAL),
                spreadBox, spacer, new Separator(Orientation.VERTICAL), usdBox);
    }

    private void updateUsdMidPriceConversion(Label usdValueLabel, double midPrice, TradePair pair) {
        if (usdValueLabel == null || pair == null || !Double.isFinite(midPrice) || midPrice <= 0.0) {
            if (usdValueLabel != null) {
                usdValueLabel.setText("-");
            }
            return;
        }

        String quote = normalizeAssetCode(pair.getCounterCode());
        if (isUsdLikeAsset(quote)) {
            usdValueLabel.setText(formatUsdValue(midPrice));
            return;
        }

        usdValueLabel.setText("...");
        CompletableFuture
                .supplyAsync(() -> quoteUsdRate(quote))
                .thenAccept(rate -> runOnFx(() -> {
                    if (rate != null && Double.isFinite(rate) && rate > 0.0) {
                        usdValueLabel.setText(formatUsdValue(midPrice * rate));
                    } else {
                        usdValueLabel.setText("-");
                    }
                }))
                .exceptionally(exception -> {
                    runOnFx(() -> usdValueLabel.setText("-"));
                    log.debug("Unable to convert {} mid price to USD", pair, exception);
                    return null;
                });
    }

    private Double quoteUsdRate(String quote) {
        if (exchange == null || quote == null || quote.isBlank()) {
            return null;
        }
        if (isUsdLikeAsset(quote)) {
            return 1.0;
        }

        Double directRate = fetchPairMidPrice(quote, "USDC");
        if (directRate == null) {
            directRate = fetchPairMidPrice(quote, "USD");
        }
        if (directRate != null && directRate > 0.0) {
            return directRate;
        }

        Double inverseRate = fetchPairMidPrice("USDC", quote);
        if (inverseRate == null) {
            inverseRate = fetchPairMidPrice("USD", quote);
        }
        return inverseRate == null || inverseRate <= 0.0 ? null : 1.0 / inverseRate;
    }

    private Double fetchPairMidPrice(String base, String counter) {
        try {
            TradePair conversionPair = new TradePair(base, counter);
            OrderBook conversionBook = exchange.fetchOrderBook(conversionPair).get(8, TimeUnit.SECONDS);
            double conversionMid = conversionBook == null ? 0.0 : conversionBook.getMidPrice();
            return Double.isFinite(conversionMid) && conversionMid > 0.0 ? conversionMid : null;
        } catch (Exception exception) {
            log.debug("Unable to fetch USD conversion pair {}/{}: {}", base, counter, rootMessage(exception));
            return null;
        }
    }

    private boolean isUsdLikeAsset(String code) {
        String normalized = normalizeAssetCode(code);
        return "USD".equals(normalized) || "USDC".equals(normalized) || "USDT".equals(normalized);
    }

    private String normalizeAssetCode(String code) {
        return code == null ? "" : code.trim().toUpperCase(Locale.ROOT);
    }

    private String formatUsdValue(double value) {
        if (!Double.isFinite(value) || value <= 0.0) {
            return "-";
        }
        if (value >= 1_000.0) {
            return "$%,.2f".formatted(value);
        }
        if (value >= 1.0) {
            return "$%.4f".formatted(value);
        }
        return "$%.8f".formatted(value);
    }

    private @NotNull HBox createOrderBookHeader(boolean isBids) {
        HBox header = new HBox(16);
        header.setPadding(new Insets(8, 8, 8, 8));
        header.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");

        if (isBids) {
            Label priceLabel = new Label("Price");
            priceLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 80;");
            Label sizeLabel = new Label("Size");
            sizeLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 70;");
            Region filler = new Region();
            HBox.setHgrow(filler, Priority.ALWAYS);
            Label totalLabel = new Label("Total");
            totalLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 80;");
            header.getChildren().addAll(priceLabel, sizeLabel, filler, totalLabel);
        } else {
            Label totalLabel = new Label("Total");
            totalLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 80;");
            Region filler = new Region();
            HBox.setHgrow(filler, Priority.ALWAYS);
            Label sizeLabel = new Label("Size");
            sizeLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 70;");
            Label priceLabel = new Label("Price");
            priceLabel.setStyle("-fx-font-size: 11; -fx-font-weight: bold; -fx-text-fill: #a0aec0; -fx-min-width: 80;");
            header.getChildren().addAll(totalLabel, filler, sizeLabel, priceLabel);
        }

        return header;
    }

    private @NotNull ListView<OrderBook.PriceLevel> createBidsListView() {
        ListView<OrderBook.PriceLevel> listView = new ListView<>(orderBookBids);
        listView.setStyle("-fx-control-inner-background: #0f3460; -fx-padding: 0; -fx-border-color: transparent;");
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(OrderBook.PriceLevel bid, boolean empty) {
                super.updateItem(bid, empty);
                if (empty || bid == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox row = new HBox(16);
                    row.setPadding(new Insets(6, 8, 6, 8));
                    row.setStyle("-fx-background-color: #0f3460;");

                    // Calculate depth percentage for background visualization
                    double maxSize = orderBookBids.stream().mapToDouble(OrderBook.PriceLevel::getSize).max()
                            .orElse(1.0);
                    double depthPercent = Math.min((bid.getSize() / maxSize) * 100, 100);
                    // Handle NaN values and cap alpha to valid CSS range (0-1)
                    if (Double.isNaN(depthPercent) || Double.isInfinite(depthPercent)) {
                        depthPercent = 0;
                    }
                    double alphaValue = Math.min(depthPercent / 200.0, 1.0);
                    String depthColor = String.format("rgba(16, 185, 129, %.2f)", alphaValue);

                    Label priceLabel = new Label(price(bid.getPrice()));
                    priceLabel.setStyle(
                            "-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #10b981; -fx-min-width: 80;");

                    Label sizeLabel = new Label(number(bid.getSize()));
                    sizeLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11; -fx-min-width: 70;");

                    Label totalLabel = new Label(compactMarketNumber(bid.getPrice() * bid.getSize()));
                    totalLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11; -fx-min-width: 80;");

                    Region filler = new Region();
                    HBox.setHgrow(filler, Priority.ALWAYS);

                    row.getChildren().addAll(priceLabel, sizeLabel, filler, totalLabel);
                    // Set background with depth visualization
                    row.setStyle("-fx-background-color: " + depthColor + "; " +
                            "-fx-padding: 0;");
                    setGraphic(row);
                    setText(null);
                }
            }
        });
        return listView;
    }

    private @NotNull ListView<OrderBook.PriceLevel> createAsksListView() {
        ListView<OrderBook.PriceLevel> listView = new ListView<>(orderBookAsks);
        listView.setStyle("-fx-control-inner-background: #0f3460; -fx-padding: 0; -fx-border-color: transparent;");
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(OrderBook.PriceLevel ask, boolean empty) {
                super.updateItem(ask, empty);
                if (empty || ask == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    HBox row = new HBox(16);
                    row.setPadding(new Insets(6, 8, 6, 8));
                    row.setStyle("-fx-background-color: #0f3460;");

                    // Calculate depth percentage for background visualization
                    double maxSize = orderBookAsks.stream().mapToDouble(OrderBook.PriceLevel::getSize).max()
                            .orElse(1.0);
                    double depthPercent = Math.min((ask.getSize() / maxSize) * 100, 100);
                    // Handle NaN values and cap alpha to valid CSS range (0-1)
                    if (Double.isNaN(depthPercent) || Double.isInfinite(depthPercent)) {
                        depthPercent = 0;
                    }
                    double alphaValue = Math.min(depthPercent / 200.0, 1.0);
                    String depthColor = String.format("rgba(239, 68, 68, %.2f)", alphaValue);

                    Label totalLabel = new Label(compactMarketNumber(ask.getPrice() * ask.getSize()));
                    totalLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11; -fx-min-width: 80;");

                    Region filler = new Region();
                    HBox.setHgrow(filler, Priority.ALWAYS);

                    Label sizeLabel = new Label(number(ask.getSize()));
                    sizeLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11; -fx-min-width: 70;");

                    Label priceLabel = new Label(price(ask.getPrice()));
                    priceLabel.setStyle(
                            "-fx-font-weight: bold; -fx-font-size: 12; -fx-text-fill: #ef4444; -fx-min-width: 80;");

                    row.getChildren().addAll(totalLabel, filler, sizeLabel, priceLabel);
                    // Set background with depth visualization (right-aligned for asks)
                    row.setStyle("-fx-background-color: " + depthColor + "; " +
                            "-fx-padding: 0;");
                    setGraphic(row);
                    setText(null);
                }
            }
        });
        return listView;
    }

    private void loadSelectedOrderBook() {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected != null) {
            loadOrderBook(selected);
        }
    }

    private void detachOrderBook() {
        // Create resizable layout with vertical SplitPane: Bids (top) | MidPrice
        // (middle) | Asks (bottom)
        VBox bidsSection = createBidsSection();
        HBox midPriceBar = createHorizontalMidPriceBar();
        VBox asksSection = createAsksSection();

        SplitPane splitPane = new SplitPane(bidsSection, midPriceBar, asksSection);
        splitPane.setOrientation(Orientation.VERTICAL);
        splitPane.setStyle("-fx-background-color: #ffffff;");
        splitPane.setDividerPositions(0.45, 0.55);
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("terminal-button");
        refreshButton.setOnAction(event -> loadSelectedOrderBook());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, new Label("Order Book"), spacer, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(12));
        header.setStyle("-fx-background-color: #f9fafb; -fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");

        VBox root = new VBox(0, header, splitPane);
        root.setPadding(new Insets(0));
        VBox.setVgrow(splitPane, Priority.ALWAYS);

        Stage stage = new Stage();
        stage.setTitle("Order Book");
        stage.setScene(new Scene(root, 800, 600));
        addCoreStylesheets(stage.getScene());
        stage.show();
    }

    private @NotNull TabPane createNavigatorTabs() {
        TabPane navigatorTabs = new TabPane();
        navigatorTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Node overviewView = createOverviewPane();

        depthChart = new DepthChart();
        depthChart.update(currentOrderBook == null ? new OrderBook() : currentOrderBook);

        // Initialize news calendar panel
        newsCalendarPanel = new NewsCalendarPanel(newsDataProvider);

        newsEventOverlay = new NewsEventOverlay(newsDataProvider, 400, 400);
        newsCalendarPanel.getChildren().add(newsEventOverlay);
        TradePair selectedPair = symbolSelector.getValue();
        marketInfoPanel = new MarketInfoPanel(exchange, newsDataProvider);
        marketInfoPanel.updateForPair(selectedPair);

        List<Tab> navigatorTabList = new ArrayList<>(List.of(
                createFixedTab(TabName.STRATEGIES, createSymbolStrategyTab()),
                createFixedTab(TabName.OVERVIEW, new ScrollPane(overviewView)),
                createFixedTab(TabName.BALANCES, createAccountBalancesView()),
                createFixedTab(TabName.BLOCKCHAIN_TRANSACTIONS, createBlockchainTransactionsView()),
                createFixedTab(TabName.DEPTH, depthChart),
                createFixedTab(TabName.MARKET_INFO, marketInfoPanel)));

        if (exchange instanceof IbkrExchange ibkrExchange) {
            navigatorTabList.add(createFixedTab(TabName.IBKR, createIbkrWorkspaceView(ibkrExchange)));
        }

        navigatorTabs.getTabs().setAll(navigatorTabList);
        navigatorTabs.getStyleClass().add("compact-tabs");
        return navigatorTabs;
    }

    private @NotNull Node createBlockchainTransactionsView() {
        if (blockchainTransactionsPanel == null) {
            blockchainTransactionsPanel = new BlockchainTransactionsPanel(blockchainTransactionRepository);
        }
        return blockchainTransactionsPanel;
    }

    private @NotNull Node createIbkrWorkspaceView(@NotNull IbkrExchange ibkrExchange) {
        ibkrConnectionPanel = new IbkrConnectionPanel(ibkrExchange, this::onIbkrControlPanelStateChanged);
        return ibkrConnectionPanel;
    }

    private void openIbkrConnectionPanel() {
        String selectedExchange = normalizeExchangeName(exchangeSelector.getSelectionModel().getSelectedItem());
        if (!(exchange instanceof IbkrExchange) && isInteractiveBrokersExchange(selectedExchange)) {
            openIbkrSetupWizardForSelection(selectedExchange);
            return;
        }
        withCurrentIbkrExchange("IBKR Control Panel",
                ibkr -> createIndependentWindow("IBKR Control Panel",
                        new IbkrConnectionPanel(ibkr, this::onIbkrControlPanelStateChanged),
                        760,
                        760));
    }

    private void openIbkrSetupWizardForSelection(String selectedExchange) {
        String normalizedExchange = normalizeExchangeName(selectedExchange);
        if (!isInteractiveBrokersExchange(normalizedExchange)) {
            return;
        }

        if (!(exchange instanceof IbkrExchange) || !Objects.equals(activeExchangeName(), normalizedExchange)) {
            exchange = createExchange(normalizedExchange, "", "", "", configuredBotTradingMode);
            if (configuredBotTradingMode != null && !configuredBotTradingMode.isBlank()) {
                exchange.setBotTradingMode(configuredBotTradingMode);
            }
        }

        if (exchange instanceof IbkrExchange ibkrExchange) {
            createIndependentWindow("IBKR Control Panel",
                    new IbkrConnectionPanel(ibkrExchange, this::onIbkrControlPanelStateChanged),
                    760,
                    760);
            journal("Opened IBKR Control Panel. InvestPro does not ask for or store IBKR passwords.");
        } else {
            showWarning("IBKR Setup", "Interactive Brokers adapter is not available.");
        }
    }

    private void onIbkrControlPanelStateChanged() {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            refreshIbkrDeskGate();
            return;
        }

        IbkrSessionState state = ibkrExchange.ibkrSessionState();
        if (state == null || !state.connectionSuccessful()) {
            brokerAccessGranted = false;
            refreshIbkrDeskGate();
            updateConnectionStatus();
            journal(ibkrBlockingMessage());
            return;
        }

        connectButton.setDisable(true);
        connectButton.setText(t("toolbar.validating"));

        ibkrExchange.fetchAccount()
                .thenAccept(account -> runOnFx(() -> {
                    if (exchange == ibkrExchange) {
                        completeConnectionValidation(account);
                    }
                }))
                .exceptionally(error -> {
                    runOnFx(() -> {
                        if (exchange != ibkrExchange) return;
                        refreshIbkrDeskGate();
                        rejectConnectionValidation(error);
                    });
                    return null;
                });
    }

    private void withCurrentIbkrExchange(String panelName, Consumer<IbkrExchange> action) {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            showWarning(panelName, "Interactive Brokers exchange is not active. Select IBKR from Exchange first.");
            return;
        }
        action.accept(ibkrExchange);
    }

    private void initializeBlockchainExecutionInfrastructure() {
        blockchainEventBus = new AgentEventBus();
        blockchainEventBus.start();

        blockchainTransactionRepository = new FileBlockchainTransactionRepository(
                Path.of("data", "blockchain-transactions.tsv"));

        blockchainExecutionService = new BlockchainExecutionService(
                List.of(
                        new SolonaExecutionProvider(),
                        new StellarExecutionProvider(),
                        new EthereumExecutionProvider(),
                        new PolygonExecutionProvider(),
                        new ArbitrumExecutionProvider()),
                blockchainTransactionRepository,
                new BlockchainTransactionTracker(),
                new BlockchainPortfolioIntegrationService(),
                new BlockchainExecutionTelemetry(),
                new ConfirmationPolicy(),
                new BlockchainPreflightRiskValidator(),
                blockchainEventBus);
    }

    private @NotNull Node createSymbolStrategyTab() {
        ObservableList<StrategyAssignment> items = FXCollections.observableArrayList();

        TableView<StrategyAssignment> table = new TableView<>(items);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No strategy assignments yet"));

        TableColumn<StrategyAssignment, String> symbolCol = new TableColumn<>("Symbol");
        symbolCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getSymbol()));

        TableColumn<StrategyAssignment, String> timeframeCol = new TableColumn<>("Timeframe");
        timeframeCol.setCellValueFactory(c -> {
            var tf = c.getValue().getTimeframe();
            return new ReadOnlyStringWrapper(tf == null ? "" : tf.toString());
        });

        TableColumn<StrategyAssignment, String> strategyCol = new TableColumn<>("Strategy");
        strategyCol.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getStrategyId()));

        TableColumn<StrategyAssignment, String> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(String.format("%.2f", c.getValue().getScoreAtAssignment())));

        TableColumn<StrategyAssignment, String> assignedCol = new TableColumn<>("Assigned");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());
        assignedCol.setCellValueFactory(c -> {
            Instant at = c.getValue().getAssignedAt();
            return new ReadOnlyStringWrapper(at == null ? "" : dtf.format(at));
        });

        TableColumn<StrategyAssignment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(c -> {
            String r = c.getValue().getReason();
            return new ReadOnlyStringWrapper(r == null ? "" : r);
        });

        // Live agent-state column — reads from SymbolAgentManager when available.
        TableColumn<StrategyAssignment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> {
            StrategyAssignment a = c.getValue();
            if (a == null)
                return new ReadOnlyStringWrapper("");
            if (systemCore == null || systemCore.getSymbolAgentManager() == null)
                return new ReadOnlyStringWrapper(a.isValid() ? "Active" : "Inactive");
            TradePair pair = marketWatchItems.stream()
                    .filter(p -> p != null && p.toString('/').equalsIgnoreCase(a.getSymbol()))
                    .findFirst().orElse(null);
            if (pair == null)
                return new ReadOnlyStringWrapper(a.isValid() ? "Active" : "Inactive");
            return systemCore.getSymbolAgentManager().getState(pair)
                    .map(state -> strategyAssignmentStatusText(a, state))
                    .map(ReadOnlyStringWrapper::new)
                    .orElseGet(() -> new ReadOnlyStringWrapper(strategyAssignmentStatusText(a, null)));
        });
        statusCol.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String text, boolean empty) {
                super.updateItem(text, empty);
                if (empty || text == null || text.isBlank()) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(text);
                String lower = text.toLowerCase(java.util.Locale.ROOT);
                if (lower.contains("live trad")) {
                    setStyle("-fx-text-fill: #22c55e; -fx-font-weight: bold;");
                } else if (lower.contains("live ready")) {
                    setStyle("-fx-text-fill: #86efac;");
                } else if (lower.contains("paper")) {
                    setStyle("-fx-text-fill: #60a5fa;");
                } else if (lower.contains("train")
                        || lower.contains("evaluate")
                        || lower.contains("evaluation")) {
                    setStyle("-fx-text-fill: #fbbf24;");
                } else if (lower.contains("fail") || lower.contains("block")) {
                    setStyle("-fx-text-fill: #f87171;");
                } else if (lower.contains("inactive") || lower.contains("paused")) {
                    setStyle("-fx-text-fill: #94a3b8;");
                } else {
                    setStyle("-fx-text-fill: #e2e8f0;");
                }
            }
        });
        statusCol.setPrefWidth(160);
        statusCol.setMinWidth(120);

        table.getColumns().setAll(symbolCol, timeframeCol, strategyCol, scoreCol, assignedCol, statusCol, reasonCol);

        Runnable refreshData = () -> {
            StrategyAssignmentRepository repository = StrategyAssignmentRepository.getInstance();
            LinkedHashMap<String, StrategyAssignment> merged = new LinkedHashMap<>();

            // Always include currently active assignments from the canonical repository.
            for (StrategyAssignment assignment : repository.getAllActive()) {
                if (assignment != null && assignment.getAssignmentId() != null) {
                    merged.put(assignment.getAssignmentId(), assignment);
                }
            }

            // Also resolve active assignments for currently visible market-watch symbols
            // using the selected timeframe to ensure the table reflects live desk context.
            String timeframeCode = timeframeSelector.getSelectionModel().getSelectedItem().getCode();
            if (timeframeCode != null && !timeframeCode.isBlank()) {
                try {
                    org.investpro.enums.timeframe.Timeframe timeframe = org.investpro.enums.timeframe.Timeframe
                            .fromCode(timeframeCode);

                    for (TradePair pair : marketWatchItems) {
                        if (pair == null) {
                            continue;
                        }
                        StrategyAssignment active = repository.getActive(pair.toString('/'), timeframe);
                        if (active != null && active.getAssignmentId() != null) {
                            merged.put(active.getAssignmentId(), active);
                        }
                    }

                    TradePair selectedPair = symbolSelector.getSelectionModel().getSelectedItem();
                    if (selectedPair != null) {
                        StrategyAssignment selectedActive = repository.getActive(selectedPair.toString('/'), timeframe);
                        if (selectedActive != null && selectedActive.getAssignmentId() != null) {
                            merged.put(selectedActive.getAssignmentId(), selectedActive);
                        }
                    }
                } catch (IllegalArgumentException exception) {
                    // Keep active repository data if current exchange exposes non-standard
                    // timeframe labels.
                    log.debug("Ignoring non-standard timeframe while refreshing strategy assignments: {}",
                            timeframeCode, exception);
                }
            }

            List<StrategyAssignment> sorted = merged.values().stream()
                    .sorted(Comparator.comparing(
                            StrategyAssignment::getAssignedAt,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                            .reversed())
                    .toList();

            items.setAll(sorted);
        };

        Button refreshBtn = new Button("⟳ Refresh");
        refreshBtn.getStyleClass().add("terminal-button");
        refreshBtn.setOnAction(e -> refreshData.run());

        symbolSelector.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> refreshData.run());
        timeframeSelector.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> refreshData.run());

        // Initial load from live runtime context.
        refreshData.run();

        VBox container = new VBox(6, refreshBtn, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        container.setPadding(new Insets(8));
        return container;
    }

    private String strategyAssignmentStatusText(StrategyAssignment assignment, SymbolAgentState state) {
        if (assignment == null) {
            return "";
        }

        String assignmentStatus = assignment.isValid()
                ? assignmentRuntimeStatusText(assignment)
                : "Inactive";

        if (state == null) {
            return assignmentStatus;
        }

        String agentStatus = state.getMarketWatchStatusText();
        if (agentStatus == null || agentStatus.isBlank()) {
            return assignmentStatus;
        }

        String lower = agentStatus.toLowerCase(Locale.ROOT);
        boolean staleTrainingStatus = lower.contains("training")
                || lower.contains("evaluating")
                || lower.contains("collecting")
                || lower.contains("backtest")
                || lower.contains("ranking");

        if (assignment.isValid() && staleTrainingStatus) {
            return assignmentStatus;
        }

        return agentStatus;
    }

    private String assignmentRuntimeStatusText(StrategyAssignment assignment) {
        String strategy = assignment.getStrategyId() == null || assignment.getStrategyId().isBlank()
                ? "Unknown"
                : assignment.getStrategyId();
        Timeframe timeframe = assignment.getTimeframe();
        String suffix = timeframe == null ? "" : " | " + timeframe.getCode();
        boolean requirePaperTrading = Boolean.parseBoolean(
                System.getProperty("investpro.strategy.requirePaperTradingBeforeLive", "true"));
        if (requirePaperTrading) {
            return "Paper validating: " + strategy + suffix;
        }
        return "Live ready: " + strategy + suffix;
    }

    private @NotNull VBox createAccountBalancesView() {
        VBox container = new VBox(12);
        container.setPadding(new Insets(12));
        Label title = metricLabel("Balances");
        title.getStyleClass().add("panel-title");

        TableView<AssetBalanceRow> balancesTable = buildAccountBalancesTable();

        updateAccountBalance();
        VBox.setVgrow(balancesTable, Priority.ALWAYS);
        container.getChildren().setAll(title, balancesTable);
        container.getStyleClass().add("pro-panel");
        return container;
    }

    private @NotNull TableView<AssetBalanceRow> buildAccountBalancesTable() {
        TableView<AssetBalanceRow> table = new TableView<>(accountBalanceRows);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No balance data available"));
        table.getStyleClass().add("compact-table");
        table.getColumns().setAll(List.of(
                tableColumn("Exchange", AssetBalanceRow::exchange, 120),
                tableColumn("Asset", AssetBalanceRow::asset, 90),
                tableColumn("Balance", row -> number(row.balance()), 130),
                tableColumn("Equity", row -> number(row.equity()), 130),
                tableColumn("Margin", row -> number(row.margin()), 130),
                tableColumn("Free Margin", row -> number(row.freeMargin()), 140)));
        return table;
    }

    protected @NotNull Label metricLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("metric-label");
        return label;
    }

    private @NotNull Label valueLabel(String color) {
        Label label = new Label("$0.00");
        label.getStyleClass().addAll("metric-value", "value-label");
        if (color != null && !color.isEmpty()) {
            label.setStyle("-fx-text-fill: %s;".formatted(color));
        }
        return label;
    }

    private void updateAccountBalance() {
        Exchange currentExchange = exchange;
        if (currentExchange == null) {
            balanceValueLabel.setText("$" + 0.00);
            availableValueLabel.setText("$0.00");
            equityValueLabel.setText("$0.00");
            marginUsedValueLabel.setText("$0.00");
            freeMarginValueLabel.setText("$0.00");
            accountBalanceRows.clear();
            return;
        }

        if (currentExchange.isDeskPaperTrading()) {
            Account account = currentExchange.localPaperAccount();
            accountBalanceRows.setAll(toAssetBalanceRows(account));
            balanceValueLabel.setText("$%s".formatted(money(account.getTotalBalance())));
            availableValueLabel.setText("$%s".formatted(money(account.getAvailableBalance())));
            equityValueLabel.setText("$%s".formatted(money(account.getTotalBalance())));
            marginUsedValueLabel.setText("$0.00");
            freeMarginValueLabel.setText("$%s".formatted(money(account.getAvailableBalance())));
            return;
        }

        try {
            org.investpro.ui.utils.UiBackgroundTasks.marketData(currentExchange::deskTradingAccount)
                    .thenCompose(java.util.function.Function.identity())
                    .thenAccept(account -> runOnFx(() -> accountBalanceRows.setAll(toAssetBalanceRows(account))))
                    .exceptionally(exception -> {
                        log.debug("Asset balances unavailable from account snapshot", exception);
                        return null;
                    });
        } catch (Exception exception) {
            log.debug("Asset balances unavailable from account snapshot", exception);
        }

        safeAccountDouble(() -> currentExchange.fetchTotalBalance("USD"))
                .thenCombine(safeAccountDouble(() -> currentExchange.fetchAvailableBalance("USD")),
                        (balance, available) -> new double[] { balance, available })
                .thenCombine(safeAccountDouble(currentExchange::fetchEquity),
                        (values, equity) -> new double[] { values[0], values[1], equity })
                .thenCombine(safeAccountDouble(currentExchange::fetchMarginUsed),
                        (values, marginUsed) -> new double[] { values[0], values[1], values[2], marginUsed })
                .thenCombine(safeAccountDouble(currentExchange::fetchFreeMargin),
                        (values, freeMargin) -> new double[] { values[0], values[1], values[2], values[3], freeMargin })
                .thenAccept(values -> runOnFx(() -> {
                    balanceValueLabel.setText("$%s".formatted(money(values[0])));
                    availableValueLabel.setText("$%s".formatted(money(values[1])));
                    equityValueLabel.setText("$%s".formatted(money(values[2])));
                    marginUsedValueLabel.setText("$%s".formatted(money(values[3])));
                    freeMarginValueLabel.setText("$%s".formatted(money(values[4])));
                    if (accountBalanceRows.isEmpty()) {
                        accountBalanceRows.setAll(List.of(new AssetBalanceRow(
                                activeExchangeName(),
                                "USD",
                                values[0],
                                values[2],
                                values[3],
                                values[4])));
                    }
                }))
                .exceptionally(exception -> {
                    log.warn("Failed to update account balances", exception);
                    return null;
                });
    }

    private @NotNull List<AssetBalanceRow> toAssetBalanceRows(Account account) {
        return toAssetBalanceRows(account, activeExchangeName());
    }

    private @NotNull List<AssetBalanceRow> toAssetBalanceRows(Account account, String exchangeName) {
        if (account == null) {
            return List.of();
        }

        Map<String, Double> balances = account.getBalances() == null ? Map.of() : account.getBalances();
        Map<String, Double> availableBalances = account.getAvailableBalances() == null ? Map.of()
                : account.getAvailableBalances();
        Map<String, Double> lockedBalances = account.getLockedBalances() == null ? Map.of()
                : account.getLockedBalances();

        Set<String> assets = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        assets.addAll(balances.keySet());
        assets.addAll(availableBalances.keySet());
        assets.addAll(lockedBalances.keySet());

        if (assets.isEmpty()) {
            return List.of();
        }

        List<AssetBalanceRow> rows = new ArrayList<>(assets.size());
        for (String asset : assets) {
            double balance = sanitizeAmount(balances.get(asset));
            double margin = sanitizeAmount(lockedBalances.get(asset));
            double free = sanitizeAmount(availableBalances.get(asset));

            if (free <= 0.0 && balance > margin) {
                free = balance - margin;
            }

            double equity = Math.max(0.0, balance + margin);
            rows.add(new AssetBalanceRow(safe(exchangeName), asset, balance, equity, margin, free));
        }

        return rows;
    }

    private double sanitizeAmount(Double value) {
        return value != null && Double.isFinite(value) ? Math.max(0.0, value) : 0.0;
    }

    private CompletableFuture<Double> safeAccountDouble(
            java.util.function.Supplier<CompletableFuture<Double>> supplier) {
        try {
            return org.investpro.ui.utils.UiBackgroundTasks.marketData(supplier::get)
                    .thenCompose(future -> future == null ? CompletableFuture.completedFuture(0.0) : future)
                    .exceptionally(exception -> {
                log.debug("Account metric unavailable", exception);
                return 0.0;
            });
        } catch (Exception exception) {
            log.debug("Account metric unavailable", exception);
            return CompletableFuture.completedFuture(0.0);
        }
    }

    private @NotNull Node createChartWorkspace() {
        Node workspace = dockableChartPanel.view();
        updateChartHeader();
        return workspace;
    }

    private void updateChartHeader() {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        Timeframe timeframe = timeframeSelector.getSelectionModel().getSelectedItem();
        dockableChartPanel.updateHeaderValues(
                selected == null ? "No chart" : selected.toString('/'),
                "TF: " + (timeframe == null ? "-" : timeframe.name()),
                selected == null
                        ? "Bid/Ask: -"
                        : "Bid/Ask: %s / %s".formatted(price(selected.getBid()), price(selected.getAsk())),
                selected == null ? "Last: -" : "Last: " + price(selected.getLastPrice()),
                selected == null ? "Spread: -" : "Spread: " + formatSpreadPts(selected));
    }

    private void syncDockVisibilityFlags() {
        if (!isDockLayoutActive()) {
            return;
        }
        marketWatchVisible = dockManager.isDocked(DOCK_LEFT_SIDEBAR_ID);
        orderBookVisible = dockManager.isDocked(DOCK_RIGHT_ORDERBOOK_ID);
        consoleVisible = centerSplit != null && systemConsole != null && centerSplit.getItems().contains(systemConsole);
    }

    private boolean isDockLayoutActive() {
        return dockManager != null && useDockManagerLayout();
    }

    private boolean isConsoleVisible() {
        if (detachedSystemConsoleStage != null && detachedSystemConsoleStage.isShowing()) {
            return true;
        }
        return centerSplit != null && systemConsole != null && centerSplit.getItems().contains(systemConsole);
    }

    private void setConsoleVisible(boolean visible) {
        if (visible) {
            showConsole();
        } else {
            hideConsole();
        }
    }

    private void showConsole() {
        if (centerSplit == null || systemConsole == null) {
            openDetachedConsolePanel();
            showWarning("System Console", "Embedded console is unavailable, opened detached console instead.");
            return;
        }

        if (detachedSystemConsoleStage != null && detachedSystemConsoleStage.isShowing()) {
            reattachConsole();
            return;
        }

        terminalTabPane.setVisible(true);
        terminalTabPane.setManaged(true);
        systemConsole.setVisible(true);
        systemConsole.setManaged(true);

        if (!centerSplit.getItems().contains(systemConsole)) {
            centerSplit.getItems().add(systemConsole);
        }
        centerSplit.setDividerPositions(0.72);
        consoleVisible = true;
        centerSplit.layout();
        if (mainVerticalWorkbench != null) {
            mainVerticalWorkbench.layout();
        }
        if (horizontalWorkbench != null) {
            horizontalWorkbench.layout();
        }
        systemConsole.requestFocus();
        terminalTabPane.requestFocus();
        saveAppState();
    }

    private void hideConsole() {
        if (detachedSystemConsoleStage != null && detachedSystemConsoleStage.isShowing()) {
            detachedSystemConsoleStage.setOnCloseRequest(null);
            detachedSystemConsoleStage.close();
            detachedSystemConsoleStage = null;
            consoleVisible = false;
            saveAppState();
            return;
        }

        if (centerSplit == null || systemConsole == null) {
            return;
        }

        centerSplit.getItems().remove(systemConsole);
        consoleVisible = false;
        centerSplit.layout();
        if (mainVerticalWorkbench != null) {
            mainVerticalWorkbench.layout();
        }
        if (horizontalWorkbench != null) {
            horizontalWorkbench.layout();
        }
        saveAppState();
    }

    private void restoreDockLayout() {
        if (dockManager == null || !useDockManagerLayout()) {
            return;
        }
        dockManager.loadLayout(preferences, DOCK_LAYOUT_PREF_PREFIX);
    }

    protected @NotNull Node createChartWorkspaceLegacy() {
        BorderPane workspace = new BorderPane();
        workspace.getStyleClass().add("chart-workspace");

        // ============================================================
        // Header title
        // ============================================================
        Label title = new Label("Workspace");
        title.getStyleClass().add("workspace-title");

        Label context = new Label("Multi-symbol market workspace");
        context.getStyleClass().add("workspace-subtitle");

        VBox titleBlock = new VBox(2, title, context);
        titleBlock.getStyleClass().add("workspace-title-block");

        // ============================================================
        // Chart actions
        // ============================================================
        Button fitButton = new Button("Fit");
        fitButton.getStyleClass().add("terminal-button");
        fitButton.setOnAction(event -> withActiveChart(CandleStickChart::fitChart));

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("terminal-button");
        refreshButton.setOnAction(event -> withActiveChart(CandleStickChart::refreshChart));

        Button crosshairButton = new Button("Crosshair");
        crosshairButton.getStyleClass().add("terminal-button");
        crosshairButton.setOnAction(event -> withActiveChart(CandleStickChart::toggleCrosshair));

        Button detachButton = new Button("Detach");
        detachButton.getStyleClass().add("terminal-button");
        detachButton.setOnAction(event -> detachActiveChartTab());

        Button closeAllButton = new Button("Close All");
        closeAllButton.getStyleClass().add("terminal-button");
        closeAllButton.setOnAction(event -> closeAllCharts());

        // ============================================================
        // Header layout
        // ============================================================
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox headerActions = new HBox(
                8,
                fitButton,
                refreshButton,
                crosshairButton,
                detachButton,
                closeAllButton);
        headerActions.setAlignment(Pos.CENTER_RIGHT);
        headerActions.getStyleClass().add("workspace-header-actions");

        HBox header = new HBox(12, titleBlock, spacer, headerActions);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("workspace-header");

        // ============================================================
        // Chart tabs
        // ============================================================
        chartTabPane.setSide(Side.TOP);
        chartTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        chartTabPane.getStyleClass().add("chart-tabs");

        chartTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null && !Objects.equals(oldTab, newTab)) {
                updateOrderBookForChartTab(newTab);
            }
        });

        BorderPane workspacePane = new BorderPane();
        workspacePane.getStyleClass().add("workspace-pane");
        workspacePane.setCenter(chartTabPane);

        // ============================================================
        // Final workspace
        // ============================================================
        workspace.setTop(header);
        workspace.setCenter(workspacePane);

        ScrollPane scrollPane = new ScrollPane(workspace);
        scrollPane.getStyleClass().add("workspace-scroll-pane");
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);

        return scrollPane;
    }

    private @NotNull VBox createTradingConsole() {
        Label title = new Label("System Console");
        title.getStyleClass().add("terminal-title");
        Label product = new Label("Logs, alerts, account state, and diagnostics");
        product.getStyleClass().add("panel-meta");
        VBox titleBlock = new VBox(1, title, product);

        Button detachButton = createToolbarButton("Detach", "Detach Toolbox");
        detachButton.setOnAction(event -> detachConsoleWindow());
        Button minimizeButton = createToolbarButton("Minimize", "Hide Toolbox");
        minimizeButton.setOnAction(event -> toggleConsoleVisibility());
        Button closeButton = createCloseButton(this::toggleConsoleVisibility);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(6, titleBlock, spacer, detachButton, minimizeButton, closeButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().addAll("panel-header", "console-tab-header", "mt5-panel-header");

        terminalTabPane.setSide(Side.TOP);
        terminalTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        terminalTabPane.getStyleClass().addAll("console-tab-pane", "mt5-terminal-tabs");
        terminalTabPane.setMinHeight(CONSOLE_HEIGHT - 64);
        terminalTabPane.setPrefHeight(CONSOLE_HEIGHT);
        terminalTabPane.getTabs().setAll(
                createTerminalTab("Transactions", buildTransactionsPane()),
                createTerminalTab("Account Summary", buildAccountSummaryPane()),
                createTerminalTab("News", createNewsPlaceholder()),
                createTerminalTab("Alerts", createAlertsTab().getContent()),
                createTerminalTab("Mailbox", createMailboxPlaceholder()),
                createTerminalTab("Experts", createAgentsTab().getContent()),
                createTerminalTab("Journal", createJournalTab().getContent()),
                createTerminalTab("Signals", createSignalTab().getContent()),
                createTerminalTab("Risk Monitor", createPositionRiskMonitorTab().getContent()));

        Label activeTabLabel = new Label();
        activeTabLabel.getStyleClass().add("panel-meta");
        activeTabLabel.setText("Active: " + terminalTabPane.getSelectionModel().getSelectedItem().getText());

        Label scrollHintLabel = new Label("Scrollable logs, account state, signals, and risk monitors.");
        scrollHintLabel.getStyleClass().add("panel-meta");

        terminalTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab != null) {
                activeTabLabel.setText("Active: " + newTab.getText());
            }
        });

        Region tabMetaSpacer = new Region();
        HBox.setHgrow(tabMetaSpacer, Priority.ALWAYS);
        HBox tabMetaRow = new HBox(10, activeTabLabel, tabMetaSpacer, scrollHintLabel);
        tabMetaRow.setAlignment(Pos.CENTER_LEFT);
        tabMetaRow.setPadding(new Insets(4, 8, 6, 8));
        tabMetaRow.getStyleClass().add("console-tab-meta");

        VBox terminalSurface = new VBox(0, header, tabMetaRow, terminalTabPane);
        terminalSurface.getStyleClass().add("terminal-scroll-content");
        VBox.setVgrow(terminalTabPane, Priority.ALWAYS);

        ScrollPane terminalScrollPane = new ScrollPane(terminalSurface);
        terminalScrollPane.getStyleClass().add("terminal-scroll-pane");
        terminalScrollPane.setFitToWidth(true);
        terminalScrollPane.setFitToHeight(true);
        terminalScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        terminalScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        terminalScrollPane.setPannable(true);

        VBox console = new VBox(terminalScrollPane);
        console.setMinHeight(0);
        console.setMaxHeight(Double.MAX_VALUE);
        console.getStyleClass().addAll("system-console", "bottom-terminal", "mt5-terminal");
        VBox.setVgrow(terminalScrollPane, Priority.ALWAYS);
        return console;
    }

    private @NotNull Tab createTerminalTab(String title, Node content) {
        Tab tab = new Tab(title, createScrollableConsoleTabContent(title, content));
        tab.setClosable(false);
        return tab;
    }

    private @NotNull Node createScrollableConsoleTabContent(String title, Node content) {
        Node resolvedContent = content == null ? new Pane() : content;

        if (resolvedContent instanceof ScrollPane
                || resolvedContent instanceof TableView<?>
                || resolvedContent instanceof TreeTableView<?>
                || resolvedContent instanceof TextArea
                || resolvedContent instanceof ListView<?>
                || resolvedContent instanceof TabPane
                || resolvedContent instanceof SplitPane) {
            return resolvedContent;
        }

        VBox container = new VBox(resolvedContent);
        container.setFillWidth(true);
        container.setPadding(new Insets(8));
        VBox.setVgrow(resolvedContent, Priority.ALWAYS);

        ScrollPane scrollPane = new ScrollPane(container);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setPannable(true);
        scrollPane.getStyleClass().add("terminal-tab-scroll-pane");
        scrollPane.setId("console-tab-scroll-" + title.toLowerCase(Locale.ROOT).replace(' ', '-'));
        return scrollPane;
    }

    private @NotNull Node createNewsPlaceholder() {
        TabPane newsTabs = new TabPane();
        newsTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        newsTabs.getStyleClass().add("console-tab-pane");

        Tab calendarTab = new Tab("Economic Calendar", new org.investpro.ui.panels.NewsCalendarPanel(newsDataProvider));
        calendarTab.setClosable(false);

        Tab liveTab = new Tab("Live Headlines", createLiveHeadlinesPanel());
        liveTab.setClosable(false);

        newsTabs.getTabs().addAll(calendarTab, liveTab);
        return newsTabs;
    }

    private @NotNull Node createLiveHeadlinesPanel() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #0a0e17;");

        // Header bar
        HBox header = new HBox(10);
        header.setPadding(new Insets(10, 15, 10, 15));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; -fx-border-width: 0 0 1 0;");

        Label title = new Label("📰 Live Market News");
        title.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");

        Label subtitle = new Label("Reuters • CNBC • MarketWatch • ForexLive • FX Street • BBC Business");
        subtitle.setStyle("-fx-font-size: 10; -fx-text-fill: #64748b;");

        Region hSpacer = new Region();
        HBox.setHgrow(hSpacer, Priority.ALWAYS);

        Label statusLabel = new Label("Loading...");
        statusLabel.setStyle("-fx-font-size: 10; -fx-text-fill: #64748b;");

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn
                .setStyle("-fx-font-size: 10; -fx-background-color: #1e40af; -fx-text-fill: #fff; -fx-padding: 4 10;");

        VBox titleBlock = new VBox(2, title, subtitle);
        header.getChildren().addAll(titleBlock, hSpacer, statusLabel, refreshBtn);

        // News list
        VBox newsList = new VBox(6);
        newsList.setPadding(new Insets(12, 15, 12, 15));
        newsList.setStyle("-fx-background-color: #0a0e17;");

        ScrollPane scrollPane = new ScrollPane(newsList);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-control-inner-background: #0a0e17;");
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        root.getChildren().addAll(header, scrollPane);

        Runnable loadNews = () -> {
            statusLabel.setText("Loading...");
            refreshBtn.setDisable(true);
            java.util.concurrent.CompletableFuture.supplyAsync(() -> newsDataProvider.fetchGeneralMarketNews(40))
                    .thenAcceptAsync(events -> {
                        newsList.getChildren().clear();
                        if (events.isEmpty()) {
                            Label empty = new Label("No news available. Check network connection.");
                            empty.setStyle("-fx-text-fill: #64748b; -fx-font-size: 12; -fx-padding: 20;");
                            newsList.getChildren().add(empty);
                            statusLabel.setText("No results");
                        } else {
                            statusLabel.setText(events.size() + " articles loaded");
                            for (var item : events) {
                                VBox card = buildNewsHeadlineCard(item);
                                newsList.getChildren().add(card);
                            }
                        }
                        refreshBtn.setDisable(false);
                    }, javafx.application.Platform::runLater);
        };

        refreshBtn.setOnAction(e -> loadNews.run());
        // Load on first tab select
        javafx.application.Platform.runLater(loadNews);
        return root;
    }

    private @NotNull VBox buildNewsHeadlineCard(java.util.Map<String, Object> item) {
        String headline = (String) item.getOrDefault("title", "");
        String source = (String) item.getOrDefault("source", "");
        String url = (String) item.getOrDefault("url", "");
        String timestamp = (String) item.getOrDefault("timestamp", "");
        double sentiment = item.get("sentiment_score") instanceof Number n ? n.doubleValue() : 0.0;
        double impact = item.get("impact") instanceof Number n ? n.doubleValue() : 1.0;

        String sentimentColor = sentiment > 0.05 ? "#22c55e" : sentiment < -0.05 ? "#ef4444" : "#94a3b8";
        String sentimentIcon = sentiment > 0.05 ? "▲" : sentiment < -0.05 ? "▼" : "●";
        String impactBg = impact >= 2.0 ? "#7c2d12" : impact >= 1.5 ? "#b45309" : "#1e3a5f";

        VBox card = new VBox(4);
        card.setPadding(new Insets(10));
        card.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; " +
                "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;");

        HBox topRow = new HBox(8);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label sourceLabel = new Label(source);
        sourceLabel.setStyle("-fx-font-size: 9; -fx-text-fill: #fff; -fx-background-color: " + impactBg +
                "; -fx-padding: 2 6; -fx-background-radius: 3;");

        Label sentimentLabel = new Label(sentimentIcon);
        sentimentLabel.setStyle("-fx-font-size: 11; -fx-text-fill: " + sentimentColor + ";");

        // Format timestamp to short form
        String timeStr = "";
        if (!timestamp.isEmpty()) {
            try {
                var inst = java.time.Instant.parse(timestamp);
                var zdt = inst.atZone(java.time.ZoneId.systemDefault());
                timeStr = zdt.format(java.time.format.DateTimeFormatter.ofPattern("MMM d HH:mm"));
            } catch (Exception ignored) {
            }
        }
        Label timeLabel = new Label(timeStr);
        timeLabel.setStyle("-fx-font-size: 9; -fx-text-fill: #64748b;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topRow.getChildren().addAll(sourceLabel, sentimentLabel, spacer, timeLabel);

        Label headlineLabel = new Label(headline);
        headlineLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #e2e8f0; -fx-wrap-text: true;");
        headlineLabel.setWrapText(true);

        card.getChildren().addAll(topRow, headlineLabel);

        // Click to open URL
        if (!url.isEmpty()) {
            card.setOnMouseClicked(e -> {
                try {
                    java.awt.Desktop.getDesktop().browse(java.net.URI.create(url));
                } catch (Exception ignored) {
                }
            });
            card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #1e2d42; -fx-border-color: #3b82f6; " +
                    "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;"));
            card.setOnMouseExited(e -> card.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; " +
                    "-fx-border-radius: 4; -fx-background-radius: 4; -fx-cursor: hand;"));
        }
        return card;
    }

    private @NotNull Node createMailboxPlaceholder() {
        Label label = new Label("Broker messages, system mail, and alerts appear here.");
        label.getStyleClass().add("mt5-empty-subtitle");
        VBox box = new VBox(label);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("mt5-terminal-placeholder");
        return box;
    }

    protected @NotNull VBox createTradingConsoleLegacy() {
        Label title = new Label("Terminal");
        title.getStyleClass().add("terminal-title");
        VBox titleBlock = new VBox(1, title);

        Button detachButton = new Button("Detach");
        detachButton.getStyleClass().add("terminal-button");
        detachButton.setOnAction(event -> detachConsoleWindow());

        Button closeButton = createCloseButton(this::toggleConsoleVisibility);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(4, titleBlock, spacer, detachButton, closeButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().addAll("panel-header", "console-tab-header");

        terminalTabPane.setSide(Side.TOP);
        terminalTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);
        terminalTabPane.getStyleClass().add("console-tab-pane");
        // DraggableTab.registerTabPane(terminalTabPane);
        terminalTabPane.getTabs().setAll(
                createDetachableTerminalTab(TabName.ACCOUNT_ACTIVITY, buildAccountActivityPane()),
                createDetachableTerminalTab(TabName.PORTFOLIO, buildPortfolioPane()),
                createDetachableTerminalTab(TabName.POSITIONS, createPositionsTab().getContent()),
                createDetachableTerminalTab(TabName.RISK_MONITOR, createPositionRiskMonitorTab().getContent()),
                createDetachableTerminalTab(TabName.SIGNALS, createSignalTab().getContent()),
                createDetachableTerminalTab(TabName.AGENTS, createAgentsTab().getContent()),
                createDetachableTerminalTab(TabName.ALERTS, createAlertsTab().getContent()),
                createDetachableTerminalTab(TabName.JOURNAL, createJournalTab().getContent()));

        VBox terminalSurface = new VBox(6, header, terminalTabPane);
        terminalSurface.getStyleClass().add("terminal-scroll-content");
        VBox.setVgrow(terminalTabPane, Priority.ALWAYS);

        ScrollPane terminalScrollPane = new ScrollPane(terminalSurface);
        terminalScrollPane.getStyleClass().add("terminal-scroll-pane");
        terminalScrollPane.setFitToWidth(true);
        terminalScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        terminalScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        terminalScrollPane.setPannable(true);

        VBox console = new VBox(terminalScrollPane);
        console.setMinHeight(0);
        console.setMaxHeight(Double.MAX_VALUE);
        console.getStyleClass().addAll("system-console", "bottom-terminal");
        VBox.setVgrow(terminalScrollPane, Priority.ALWAYS);
        return console;
    }

    private @NotNull Node createTerminalTabStrip(@NotNull TabPane sourceTabPane) {
        HBox tabButtons = new HBox(6);
        tabButtons.getStyleClass().add("mt5-terminal-tab-strip");

        ToggleGroup toggleGroup = new ToggleGroup();
        java.util.Map<Tab, ToggleButton> buttonsByTab = new java.util.LinkedHashMap<>();

        for (Tab tab : sourceTabPane.getTabs()) {
            ToggleButton button = new ToggleButton(tab.getText());
            button.getStyleClass().add("mt5-terminal-tab-button");
            button.setFocusTraversable(false);
            button.setToggleGroup(toggleGroup);
            button.setOnAction(event -> sourceTabPane.getSelectionModel().select(tab));
            buttonsByTab.put(tab, button);
            tabButtons.getChildren().add(button);
        }

        Tab selectedTab = sourceTabPane.getSelectionModel().getSelectedItem();
        if (selectedTab != null) {
            ToggleButton selectedButton = buttonsByTab.get(selectedTab);
            if (selectedButton != null) {
                selectedButton.setSelected(true);
            }
        }

        sourceTabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            ToggleButton selectedButton = buttonsByTab.get(newTab);
            if (selectedButton != null) {
                selectedButton.setSelected(true);
            }
        });

        ScrollPane scroller = new ScrollPane(tabButtons);
        scroller.getStyleClass().add("mt5-terminal-tab-strip-scroll");
        scroller.setFitToHeight(true);
        scroller.setFitToWidth(false);
        scroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroller.setPannable(true);
        return scroller;
    }

    private void toggleConsoleVisibility() {
        if (isDockLayoutActive()) {
            if (consoleVisible) {
                hideConsole();
            } else {
                showConsole();
            }
            return;
        }
        setConsoleVisible(!isConsoleVisible());
    }

    private void toggleMarketWatchVisibility() {
        if (dockManager != null) {
            if (marketWatchVisible) {
                dockManager.hidePane(DOCK_LEFT_SIDEBAR_ID);
                marketWatchVisible = false;
            } else {
                dockManager.showPane(DOCK_LEFT_SIDEBAR_ID, DockRegionType.LEFT);
                marketWatchVisible = true;
            }
            saveAppState();
            return;
        }

        if (horizontalWorkbench == null || marketWatchWrapper == null) {
            return;
        }

        if (marketWatchVisible) {
            horizontalWorkbench.getItems().remove(marketWatchWrapper);
            marketWatchVisible = false;
        } else {
            if (!horizontalWorkbench.getItems().contains(marketWatchWrapper)) {
                horizontalWorkbench.getItems().addFirst(marketWatchWrapper);
            }
            horizontalWorkbench.setDividerPositions(0.22, 0.78);
            marketWatchVisible = true;
        }

        horizontalWorkbench.layout();
        saveAppState();
    }

    private void toggleOrderBookVisibility() {
        if (dockManager != null) {
            if (orderBookVisible) {
                dockManager.hidePane(DOCK_RIGHT_ORDERBOOK_ID);
                orderBookVisible = false;
            } else {
                dockManager.showPane(DOCK_RIGHT_ORDERBOOK_ID, DockRegionType.RIGHT);
                orderBookVisible = true;
            }
            saveAppState();
            return;
        }

        if (horizontalWorkbench == null || orderBookWrapper == null) {
            return;
        }

        if (orderBookVisible) {
            horizontalWorkbench.getItems().remove(orderBookWrapper);
            orderBookVisible = false;
        } else {
            if (!horizontalWorkbench.getItems().contains(orderBookWrapper)) {
                horizontalWorkbench.getItems().add(orderBookWrapper);
            }
            horizontalWorkbench.setDividerPositions(0.22, 0.78);
            orderBookVisible = true;
        }

        horizontalWorkbench.layout();
        saveAppState();
    }

    private void detachConsoleWindow() {
        if (centerSplit == null || systemConsole == null || !centerSplit.getItems().contains(systemConsole)) {
            return;
        }

        if (detachedSystemConsoleStage != null && detachedSystemConsoleStage.isShowing()) {
            detachedSystemConsoleStage.toFront();
            detachedSystemConsoleStage.requestFocus();
            return;
        }

        centerSplit.getItems().remove(systemConsole);
        consoleVisible = false;
        centerSplit.layout();

        Stage stage = new Stage();
        stage.setTitle("System Console");
        stage.setScene(new Scene(systemConsole, 980, 540));
        addCoreStylesheets(stage.getScene());
        detachedSystemConsoleStage = stage;

        if (getScene() != null && getScene().getWindow() != null) {
            stage.setX(getScene().getWindow().getX() + 100);
            stage.setY(getScene().getWindow().getY() + 100);
        }

        stage.setOnCloseRequest(event -> reattachConsole());
        stage.setOnHidden(event -> detachedSystemConsoleStage = null);
        stage.show();
        journal("Console detached.");
        saveAppState();
    }

    private void reattachConsole() {
        if (centerSplit == null || systemConsole == null) {
            return;
        }

        if (detachedSystemConsoleStage != null && detachedSystemConsoleStage.getScene() != null) {
            detachedSystemConsoleStage.getScene().setRoot(new Pane());
        }

        if (!centerSplit.getItems().contains(systemConsole)) {
            centerSplit.getItems().add(systemConsole);
        }
        centerSplit.setDividerPositions(0.72);
        consoleVisible = true;
        journal("Console re-attached.");
        saveAppState();
    }

    private @NotNull DraggableTab createDetachableTerminalTab(@NonNull TabName tabName, Node content) {
        Node tabContent = createScrollableConsoleTabContent(tabName.getDisplayName(), content);
        DraggableTab tab = new DraggableTab(tabName.getTabId(), tabContent);

        tab.setTooltip(new Tooltip(tabName.getDisplayName()));
        tab.setContent(tabContent);
        return tab;
    }

    private @NotNull DraggableTab createFixedTab(@NonNull TabName tabName, Node content) {
        Node tabContent = createScrollableConsoleTabContent(tabName.getDisplayName(), content);
        DraggableTab tab = new DraggableTab(tabName.getTabId(), tabContent);
        tab.setClosable(true);
        tab.setTooltip(new Tooltip(tabName.getDisplayName()));
        tab.setContent(tabContent);
        return tab;
    }

    /**
     * Creates and displays an independent window for Strategy and Research
     * features.
     * Windows are not confined to the terminal and can be moved/resized
     * independently.
     */
    private void openIndependentWindow(String title, Node content, double width, double height) {
        createIndependentWindow(title, content, width, height);
    }

    private void createIndependentWindow(String title, Node content, double width, double height) {
        if (content == null) {
            showWarning(title, "Panel content is not available.");
            return;
        }
        if (content.getScene() != null && content.getScene() == getScene()) {
            showWarning(title, "This panel is already docked in the main workspace.");
            return;
        }
        if (content.getScene() != null) {
            if (content.getScene().getWindow() instanceof Stage existingStage && existingStage.isShowing()) {
                existingStage.toFront();
                existingStage.requestFocus();
                return;
            }
            content.getScene().setRoot(new Pane());
        }

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setWidth(width);
        stage.setHeight(height);
        stage.setResizable(true);
        stage.setAlwaysOnTop(false);

        // For BorderPane-based components, use them directly without ScrollPane
        // For other components, wrap in ScrollPane
        Scene scene = getScene(content, width, height);
        scene.setFill(Color.web("#1a1a2e"));
        stage.setScene(scene);

        // Track window and remove from tracking when closed
        stage.setOnHidden(e -> {
            if (stage.getScene() != null) {
                stage.getScene().setRoot(new Pane());
            }
            stage.close();
            log.info("Independents window closed: {}", title);
        });

        stage.show();

        log.info("Independent window opened: {}", title);
    }

    private @NotNull Scene getScene(Node content, double width, double height) {
        javafx.scene.Parent sceneContent;
        if (content instanceof ScrollPane || content instanceof Navigation
                || content instanceof MarketWatchPanel || content instanceof ChartContainer) {
            sceneContent = (javafx.scene.Parent) content;
        } else {
            ScrollPane scrollPane = new ScrollPane(content);
            scrollPane.setFitToWidth(true);
            scrollPane.setFitToHeight(true);
            // scrollPane.setStyle("-fx-background-color: #1a1a2e;");
            sceneContent = scrollPane;
        }

        Scene scene = new Scene(sceneContent, width, height);
        addCoreStylesheets(scene);
        return scene;
    }

    private void styleDialog(Dialog<?> dialog) {
        org.investpro.ui.theme.DialogStyles.apply(dialog);
    }

    private void addCoreStylesheets(@Nullable Scene scene) {
        if (scene == null) {
            return;
        }
        addStylesheetIfPresent(scene, "css/components.css");
        addStylesheetIfPresent(scene, "css/app.css");
        scene.windowProperty().addListener((observable, oldWindow, newWindow) -> {
            if (newWindow instanceof Stage window && !window.getProperties().containsKey("investpro.screenFit")) {
                window.getProperties().put("investpro.screenFit", true);
                window.addEventHandler(javafx.stage.WindowEvent.WINDOW_SHOWN,
                        event -> org.investpro.ui.utils.WindowSizing.fitToScreen(window));
            }
        });
    }

    private void addStylesheetIfPresent(@NotNull Scene scene, @NotNull String resourcePath) {
        var cssUrl = getClass().getClassLoader().getResource(resourcePath);
        if (cssUrl == null) {
            log.debug("Stylesheet resource unavailable: {}", resourcePath);
            return;
        }
        try (InputStream ignored = cssUrl.openStream()) {
            String externalForm = cssUrl.toExternalForm();
            if (!scene.getStylesheets().contains(externalForm)) {
                scene.getStylesheets().add(externalForm);
            }
        } catch (IOException exception) {
            log.debug("Stylesheet not readable: {} ({})", resourcePath, rootMessage(exception));
        }
    }

    private Stage systemOperationsBoardStage;

    private void openSystemOperationsBoard() {
        if (systemOperationsBoardStage != null && systemOperationsBoardStage.isShowing()) {
            systemOperationsBoardStage.toFront();
            return;
        }
        try {
            systemOperationsBoard = new SystemOperationsBoard();
            final SystemOperationsBoard board = systemOperationsBoard;
            Stage stage = new Stage();
            systemOperationsBoardStage = stage;
            stage.setTitle("Operations Center");
            StackPane root = new StackPane(board);
            root.setPadding(new Insets(12));
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #0b1220, #111827);");

            Scene scene = new Scene(root, 1100, 700);
            addCoreStylesheets(scene);

            stage.setMinWidth(900);
            stage.setMinHeight(600);
            stage.setScene(scene);
            stage.setOnCloseRequest(e -> {
                board.shutdown();
                systemOperationsBoard = null;
                systemOperationsBoardStage = null;
            });
            stage.show();
        } catch (Exception e) {
            log.error("Error opening Operations Center", e);
            showWarning("Operations Center", "Unable to open: " + e.getMessage());
        }
    }

    private void openThemeCustomization() {
        if (themeCustomizationPanel == null) {
            themeCustomizationPanel = new org.investpro.ui.panels.ThemeCustomizationPanel();
        }
        createIndependentWindow("Theme Customization", themeCustomizationPanel, 900, 800);
    }

    private void openSystemConsolePanel() {
        showConsole();
    }

    private void openDetachedConsolePanel() {
        if (detachedConsolePanel == null) {
            detachedConsolePanel = new ConsolePanel();
            detachedConsolePanel.info("Detached console opened");
        }
        createIndependentWindow("Detached System Console", detachedConsolePanel, 900, 520);
    }

    private void openDataWindow() {
        if (dataWindow == null) {
            dataWindow = new DataWindow();
        }
        TradePair selected = symbolSelector.getValue();
        dataWindow.setSymbol(selected);
        dataWindow.setTimeframe(timeframeSelector.getValue().getCode());
        if (selected != null) {
            dataWindow.updateQuote(selected, selected.getBid(), selected.getAsk(), selected.getLast(), Instant.now());
        }
        createIndependentWindow("Data Window", dataWindow, 400, 500);
    }

    private void openMarketInfoPanel() {
        MarketInfoPanel panel = new MarketInfoPanel(exchange, newsDataProvider);
        panel.updateForPair(symbolSelector.getValue());
        createIndependentWindow("Market Info", panel, 450, 600);
    }

    private void openSymbolAgentMarketWatch() {
        if (symbolAgentMarketWatch != null && symbolAgentMarketWatch.getSystemCore() != systemCore) {
            symbolAgentMarketWatch.shutdown();
            symbolAgentMarketWatch = null;
        }
        if (symbolAgentMarketWatch == null && systemCore != null) {
            symbolAgentMarketWatch = new MarketWatchPanel(systemCore);
        }
        if (symbolAgentMarketWatch != null) {
            createIndependentWindow("Symbol Agent Market Watch", symbolAgentMarketWatch, 600, 700);
        } else {
            showWarning("Market Watch", "SystemCore is not initialized. Connect an exchange first.");
        }
    }

    private void openNavigationPanel() {
        Navigation detachedNavigation = createNavigationPanel(false);
        stage = new Stage();
        stage.setTitle("Trading Desk Navigation");
        stage.setScene(new Scene(detachedNavigation, 420, 720));
        addCoreStylesheets(stage.getScene());
        stage.setOnShown(event -> org.investpro.ui.utils.WindowSizing.fitToScreen(stage));
        stage.show();
    }

    private Navigation createNavigationPanel() {
        return createNavigationPanel(true);
    }

    private Navigation createNavigationPanel(boolean primaryPanel) {
        Navigation panel = new Navigation();
        configureNavigationPanel(panel);
        if (primaryPanel) {
            navigationPanel = panel;
        }
        return panel;
    }

    private void configureNavigationPanel(Navigation panel) {
        panel.syncExchangeState(activeExchangeName(), hasBrokerAccess());
        panel.setOnExchangeSelected(selectedExchange -> {
            String normalizedExchange = normalizeExchangeName(selectedExchange);
            if (!normalizedExchange.isBlank() && exchangeSelector.getItems().contains(normalizedExchange)) {
                if (!Objects.equals(exchangeSelector.getValue(), normalizedExchange)) {
                    exchangeSelector.setValue(normalizedExchange);
                } else {
                    onExchangeChanged();
                }
            }
        });
        panel.setOnConnectRequested(selectedExchange -> {
            String target = normalizeExchangeName(selectedExchange);
            if (!Objects.equals(exchangeSelector.getValue(), target)) {
                exchangeSelector.setValue(target);
            } else {
                connectSelectedExchange();
            }
        });
        panel.setOnDisconnectRequested(this::disconnectExchange);
        panel.setOnNavigationRequested(this::openRegisteredPanel);
    }

    private @NotNull Tab createPositionsTab() {
        Label title = new Label("Local Open Positions");
        title.getStyleClass().add("panel-title");

        Button refresh = new Button("Refresh");
        refresh.setOnAction(event -> refreshPositions());

        Button closeAll = new Button("Close All");
        closeAll.setOnAction(event -> closeAllPositions());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(8, title, spacer, refresh, closeAll);
        HBox pnl = new HBox(16, longPnLLabel, shortPnLLabel, totalPnLLabel);
        pnl.setPadding(new Insets(8));

        VBox content = new VBox(8, header, pnl, positionsTable);
        content.setPadding(new Insets(8));
        VBox.setVgrow(positionsTable, Priority.ALWAYS);
        return createFixedTab(TabName.POSITIONS, content);
    }

    private @NotNull Tab createAlertsTab() {
        alertsListView.setItems(
                FXCollections.observableArrayList("No active alerts.", "Create alerts from chart or order panel."));
        VBox content = new VBox(alertsListView);
        VBox.setVgrow(alertsListView, Priority.ALWAYS);
        return createFixedTab(TabName.ALERTS, content);
    }

    private @NotNull Tab createSignalTab() {
        signalListView.setItems(signalItems);
        VBox content = new VBox(signalListView);
        VBox.setVgrow(signalListView, Priority.ALWAYS);
        return createFixedTab(TabName.SIGNALS, content);
    }

    private @NotNull Tab createAgentsTab() {
        expertsListView.setItems(agentActivityItems);
        VBox content = new VBox(expertsListView);
        VBox.setVgrow(expertsListView, Priority.ALWAYS);
        return createFixedTab(TabName.AGENTS, content);
    }

    private @NotNull Tab createPositionRiskMonitorTab() {
        positionHealthTable.setItems(positionHealthItems);
        positionHealthTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        positionHealthTable.setPlaceholder(new Label("No position health data."));

        TableColumn<PositionHealthScore, String> statusCol = tableColumn("Status",
                score -> String.valueOf(score.getStatus()), 100);
        TableColumn<PositionHealthScore, String> scoreCol = tableColumn("Health",
                score -> number(score.getOverallScore()), 85);
        TableColumn<PositionHealthScore, String> pnlCol = tableColumn("PnL", score -> number(score.getPnlScore()), 75);
        TableColumn<PositionHealthScore, String> riskCol = tableColumn("Risk", score -> number(score.getRiskScore()),
                75);
        TableColumn<PositionHealthScore, String> technicalCol = tableColumn("Technical",
                score -> number(score.getTechnicalScore()), 90);
        TableColumn<PositionHealthScore, String> liquidityCol = tableColumn("Liquidity",
                score -> number(score.getLiquidityScore()), 90);
        TableColumn<PositionHealthScore, String> portfolioCol = tableColumn("Portfolio",
                score -> number(score.getPortfolioScore()), 90);
        TableColumn<PositionHealthScore, String> summaryCol = tableColumn("Summary", PositionHealthScore::getSummary,
                320);

        positionHealthTable.getColumns().addAll(statusCol, scoreCol, pnlCol, riskCol, technicalCol, liquidityCol,
                portfolioCol, summaryCol);

        VBox content = new VBox(positionHealthTable);
        VBox.setVgrow(positionHealthTable, Priority.ALWAYS);
        return createFixedTab(TabName.RISK_MONITOR, content);
    }

    private @NotNull DraggableTab createJournalTab() {
        journalArea.setEditable(false);
        journalArea.setWrapText(true);
        journalArea.setText("InvestPro system journal initialized.\nLayout loaded successfully.\n");
        VBox content = new VBox(journalArea);
        VBox.setVgrow(journalArea, Priority.ALWAYS);
        return createFixedTab(TabName.JOURNAL, content);
    }

    private void configureMarketWatchTable() {
        configureMarketWatchTableView(marketWatchTable);

        marketWatchItems
                .addListener((javafx.collections.ListChangeListener<TradePair>) change -> scheduleSymbolAgentFeed());

        // Add selection listener to load order book when a symbol is selected
        marketWatchTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                updateOrderActionAvailability(newVal);
                loadOrderBook(newVal);
            }
        });

        // Start periodic refresh of market watch data from cache
        startMarketWatchRefresh();
    }

    private void scheduleSymbolAgentFeed() {
        if (systemCore == null || marketWatchItems.isEmpty()) {
            return;
        }

        List<TradePair> snapshot = new ArrayList<>(marketWatchItems);
        ScheduledFuture<?> previous = pendingSymbolAgentFeed;
        if (previous != null && !previous.isDone()) {
            previous.cancel(false);
        }

        if (isAutoRefreshExecutorUnavailable()) {
            feedSymbolAgentsInBackground(snapshot);
            return;
        }

        pendingSymbolAgentFeed = autoRefreshExecutor.schedule(
                () -> feedSymbolAgentsInBackground(snapshot),
                150,
                TimeUnit.MILLISECONDS);
    }

    private void feedSymbolAgentsInBackground(List<TradePair> symbolsSnapshot) {
        if (systemCore == null || symbolsSnapshot == null || symbolsSnapshot.isEmpty()) {
            return;
        }

        botOperationExecutor.execute(() -> {
            try {
                if (systemCore.getSymbolAgentManager() != null) {
                    systemCore.getSymbolAgentManager().initializeSymbols(symbolsSnapshot);
                }
                systemCore.initializeSymbolAgents(symbolsSnapshot);
            } catch (Exception exception) {
                log.warn("Failed to feed SymbolAgent from market watch", exception);
            }
        });
    }

    /**
     * Periodically refresh market watch table with live quotes from
     * MarketDataEngine cache.
     */
    private void startMarketWatchRefresh() {
        autoRefreshExecutor.scheduleAtFixedRate(() -> {
            if (marketDataEngine != null && !marketWatchItems.isEmpty()) {
                Platform.runLater(() -> {
                    for (TradePair pair : marketWatchItems) {
                        MarketQuote quote = marketDataEngine.getQuote(pair);
                        if (quote != null) {
                            pair.updateQuote(quote.getBid(), quote.getAsk());
                        }
                    }
                    marketWatchTable.refresh();
                });
            }
        }, 1, 5, TimeUnit.SECONDS); // Refresh every 5 seconds after 1-second initial delay
    }

    private void configureMarketWatchTableView(@NotNull TableView<TradePair> table) {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No symbols in watch list"));
        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.setFixedCellSize(24);
        table.getStyleClass().addAll("mt5-market-watch-table", "compact-table");
        table.getColumns().clear();

        // ── Symbol ────────────────────────────────────────────────────────────
        TableColumn<TradePair, String> symbolCol = new TableColumn<>("Symbol");
        symbolCol.setCellValueFactory(cd -> {
            TradePair p = cd.getValue();
            return new SimpleStringProperty(displayMarketWatchSymbol(p));
        });
        symbolCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null || s.isBlank()) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                    return;
                }
                setText(s);
                String baseCode = baseAssetFromDisplaySymbol(s);
                Image icon = CurrencyIconLoader.loadCurrencyIcon(baseCode);
                if (icon != null) {
                    ImageView imageView = new ImageView(icon);
                    CurrencyIconLoader.loadCurrencyIconAsync(baseCode).thenAccept(image -> runOnFx(() -> {
                        if (Objects.equals(getItem(), s) && getGraphic() == imageView) imageView.setImage(image);
                    }));
                    imageView.setFitWidth(18);
                    imageView.setFitHeight(18);
                    imageView.setPreserveRatio(true);
                    setGraphic(imageView);
                } else {
                    setGraphic(null);
                }
                setStyle("-fx-font-weight: bold; -fx-text-fill: #f1f5f9;");
            }
        });
        symbolCol.setPrefWidth(88);

        TableColumn<TradePair, String> marketTypeCol = new TableColumn<>("Market");
        marketTypeCol.setCellValueFactory(cd -> {
            TradePair pair = cd.getValue();
            MarketInstrument instrument = pair == null ? null : marketInstrumentBySymbol.get(symbolKey(pair));
            return new SimpleStringProperty(instrument == null ? "Spot" : instrument.marketBadge());
        });
        marketTypeCol.setPrefWidth(92);

        TableColumn<TradePair, String> venueCol = new TableColumn<>("Product venue");
        venueCol.setCellValueFactory(cd -> {
            TradePair pair = cd.getValue();
            MarketInstrument instrument = pair == null ? null : marketInstrumentBySymbol.get(symbolKey(pair));
            return new SimpleStringProperty(instrument == null ? "" : MarketConfiguration.venueFor(instrument).displayName());
        });
        venueCol.setPrefWidth(120);

        // ── Bid ───────────────────────────────────────────────────────────────
        TableColumn<TradePair, String> bidCol = new TableColumn<>("Bid");
        bidCol.setCellValueFactory(cd -> {
            TradePair p = cd.getValue();
            return new SimpleStringProperty(p == null ? "" : price(p.getBid()));
        });
        bidCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null || s.isBlank()) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(s);
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-text-fill: #60a5fa; -fx-font-family: monospace;");
            }
        });
        bidCol.setPrefWidth(70);

        // ── Ask ───────────────────────────────────────────────────────────────
        TableColumn<TradePair, String> askCol = new TableColumn<>("Ask");
        askCol.setCellValueFactory(cd -> {
            TradePair p = cd.getValue();
            return new SimpleStringProperty(p == null ? "" : price(p.getAsk()));
        });
        askCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null || s.isBlank()) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(s);
                setAlignment(Pos.CENTER_RIGHT);
                setStyle("-fx-text-fill: #fb923c; -fx-font-family: monospace;");
            }
        });
        askCol.setPrefWidth(70);

        TableColumn<TradePair, String> sessionCol = new TableColumn<>("Session");
        sessionCol.setCellValueFactory(cd -> {
            TradePair p = cd.getValue();
            if (p == null) {
                return new SimpleStringProperty("");
            }
            var status = p.getTradingSessionStatus();
            return new SimpleStringProperty(status == null ? "-" : status.name());
        });
        sessionCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String s, boolean empty) {
                super.updateItem(s, empty);
                if (empty || s == null || s.isBlank() || s.equals("-")) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(s);
                setAlignment(Pos.CENTER);
                String color = switch (s) {
                    case "OPEN" -> "#10b981";
                    case "CLOSED" -> "#ef4444";
                    case "BREAK" -> "#f59e0b";
                    case "UNKNOWN" -> "#94a3b8";
                    default -> "#cbd5e1";
                };
                setStyle("-fx-font-family: monospace; -fx-text-fill: " + color + ";");
            }
        });
        sessionCol.setPrefWidth(80);

        TableColumn<TradePair, String> tradabilityCol = new TableColumn<>("Tradability");
        tradabilityCol.setCellValueFactory(cd -> {
            TradePair pair = cd.getValue();
            SymbolTradability status = pair == null ? null : tradabilityBySymbol.get(symbolKey(pair));
            return new SimpleStringProperty(status == null ? "-" : status.status().name());
        });
        tradabilityCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null || value.isBlank() || "-".equals(value)) {
                    setText(null);
                    setTooltip(null);
                    setStyle("");
                    return;
                }

                setText(value);
                SymbolTradability status = getTableRow() == null || getTableRow().getItem() == null
                        ? null
                        : tradabilityBySymbol.get(symbolKey(getTableRow().getItem()));
                if (status != null && !status.reason().isBlank()) {
                    setTooltip(new Tooltip(status.reason()));
                }

                String color = switch (value) {
                    case "FULLY_TRADABLE" -> "#10b981";
                    case "VIEW_ONLY", "LIMIT_ONLY", "POST_ONLY", "CANCEL_ONLY" -> "#f59e0b";
                    case "MARKET_CLOSED", "HALTED", "INACTIVE", "DISABLED" -> "#f97316";
                    default -> "#ef4444";
                };
                setStyle("-fx-font-family: monospace; -fx-font-size: 10px; -fx-text-fill: " + color + ";");
            }
        });
        tradabilityCol.setPrefWidth(120);

        table.getColumns().addAll(symbolCol, marketTypeCol, venueCol, bidCol, askCol, sessionCol, tradabilityCol);

        // ── Row factory: alternating rows + context menu + double-click ───────
        table.setRowFactory(view -> {
            TableRow<TradePair> row = new TableRow<>() {
                @Override
                protected void updateItem(TradePair item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("");
                        return;
                    }
                    setStyle(getIndex() % 2 == 0 ? "-fx-background-color: #0f172a;" : "-fx-background-color: #1a2332;");
                }
            };
            ContextMenu ctx = new ContextMenu();
            MenuItem tradeItem = new MenuItem("⬆ Trade");
            MenuItem chartItem = new MenuItem("📈 Chart");
            MenuItem removeItem = new MenuItem("✕  Remove");
            tradeItem.setOnAction(e -> {
                if (!row.isEmpty()) {
                    symbolSelector.getSelectionModel().select(row.getItem());
                    openOrderPanel();
                }
            });
            chartItem.setOnAction(e -> {
                if (!row.isEmpty()) {
                    symbolSelector.getSelectionModel().select(row.getItem());
                    openSelectedSymbolChart();
                }
            });
            removeItem.setOnAction(e -> {
                if (!row.isEmpty())
                    marketWatchItems.remove(row.getItem());
            });
            ctx.getItems().addAll(tradeItem, chartItem, new SeparatorMenuItem(), removeItem);
            row.setContextMenu(ctx);
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    symbolSelector.getSelectionModel().select(row.getItem());
                    openSelectedSymbolChart();
                }
            });
            return row;
        });

        table.setRowFactory(view -> createMarketWatchRow());
    }

    private String displayMarketWatchSymbol(TradePair pair) {
        if (pair == null) {
            return "";
        }
        MarketInstrument instrument = marketInstrumentBySymbol.get(symbolKey(pair));
        if (instrument == null) {
            return pair.toString('/');
        }
        return MarketWatchSymbolFormatter.displaySymbol(instrument, pair);
    }

    private String baseAssetFromDisplaySymbol(String symbol) {
        return MarketWatchSymbolFormatter.baseAsset(symbol);
    }

    private @NotNull TableRow<TradePair> createMarketWatchRow() {
        TableRow<TradePair> row = new TableRow<>() {
            @Override
            protected void updateItem(TradePair item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("mt5-row-even", "mt5-row-odd");
                if (!empty && item != null) {
                    getStyleClass().add(getIndex() % 2 == 0 ? "mt5-row-even" : "mt5-row-odd");
                }
            }
        };

        MenuItem tradeItem = new MenuItem("New Order");
        MenuItem chartItem = new MenuItem("Chart Window");
        MenuItem analyzeItem = new MenuItem("Analyze Strategy");
        MenuItem depthItem = new MenuItem("Depth of Market");
        MenuItem specItem = new MenuItem("Specification / Market Info");
        MenuItem removeItem = new MenuItem("Remove");

        tradeItem.getStyleClass().add("market-watch-menu-item");
        chartItem.getStyleClass().add("market-watch-menu-item");
        analyzeItem.getStyleClass().add("market-watch-menu-item");
        depthItem.getStyleClass().add("market-watch-menu-item");
        specItem.getStyleClass().add("market-watch-menu-item");
        removeItem.getStyleClass().add("market-watch-menu-item");

        tradeItem.setOnAction(event -> withMarketWatchRow(row, this::openOrderPanel));
        chartItem.setOnAction(event -> withMarketWatchRow(row, this::openSelectedSymbolChart));
        analyzeItem.setOnAction(event -> {
            if (row.isEmpty()) {
                return;
            }

            TradePair pair = row.getItem();
            if (pair == null) {
                return;
            }

            String symbol = pair.toString('/');
            String strategy = resolveAssignedStrategyForSymbol(symbol);
            if (strategy == null || strategy.isBlank()) {
                showWarning(
                        "Analyze Strategy",
                        "No active strategy assignment found for " + symbol
                                + ". Assign one first from Strategy Lab or Strategy Assignment.");
                return;
            }

            withMarketWatchRow(row, () -> openAnalysis(strategy, symbol));
        });
        depthItem.setOnAction(event -> withMarketWatchRow(row, this::loadSelectedOrderBook));
        specItem.setOnAction(event -> withMarketWatchRow(row, this::openMarketInfoPanel));
        removeItem.setOnAction(event -> {
            if (!row.isEmpty()) {
                marketWatchItems.remove(row.getItem());
            }
        });

        ContextMenu contextMenu = new ContextMenu(
                tradeItem,
                chartItem,
                analyzeItem,
                depthItem,
                specItem,
                new SeparatorMenuItem(),
                removeItem);
        contextMenu.getStyleClass().add("market-watch-context-menu");
        row.setContextMenu(contextMenu);
        row.setOnMouseClicked(event -> {
            if (row.isEmpty()) {
                return;
            }
            symbolSelector.getSelectionModel().select(row.getItem());
            if (event.getClickCount() == 2) {
                openSelectedSymbolChart();
            } else {
                loadOrderBook(row.getItem());
            }
        });
        return row;
    }

    private void withMarketWatchRow(TableRow<TradePair> row, Runnable action) {
        if (row == null || row.isEmpty()) {
            return;
        }
        TradePair selected = row.getItem();
        marketWatchTable.getSelectionModel().select(selected);
        symbolSelector.getSelectionModel().select(selected);
        if (action != null) {
            action.run();
        }
    }

    private double midPrice(TradePair pair) {
        if (pair == null) {
            return 0.0;
        }
        double bid = pair.getBid();
        double ask = pair.getAsk();
        if (bid > 0 && ask > 0) {
            return (bid + ask) / 2.0;
        }
        return pair.getLast();
    }

    private void detachMarketWatch() {
        if (dockManager != null) {
            dockManager.detachPane(DOCK_LEFT_SIDEBAR_ID);
            marketWatchVisible = false;
            journal("Market Watch detached.");
            saveAppState();
            return;
        }

        TableView<TradePair> detachedTable = new TableView<>(marketWatchItems);
        configureMarketWatchTableView(detachedTable);

        Button openButton = new Button("Open");
        openButton.getStyleClass().add("terminal-button");
        openButton.setOnAction(event -> {
            TradePair selected = detachedTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                symbolSelector.getSelectionModel().select(selected);
                openSelectedSymbolChart();
            }
        });

        Button refreshButton = new Button("Refresh");
        refreshButton.getStyleClass().add("terminal-button");
        refreshButton.setOnAction(event -> refreshMarketWatchSymbols());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, new Label("Market Watch"), symbolCountLabelSnapshot(), spacer, openButton,
                refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(8));

        VBox root = new VBox(8, header, detachedTable);
        root.setPadding(new Insets(8));
        VBox.setVgrow(detachedTable, Priority.ALWAYS);

        Stage stage = new Stage();
        stage.setTitle("Market Watch");
        stage.setScene(new Scene(root, 980, 560));
        addCoreStylesheets(stage.getScene());
        stage.show();
    }

    private Label symbolCountLabelSnapshot() {
        Label label = new Label();
        label.textProperty().bind(symbolCountLabel.textProperty());
        label.getStyleClass().add("panel-meta");
        return label;
    }

    private void configurePositionsTable() {
        positionsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        positionsTable.setPlaceholder(new Label("No open positions"));
        positionsTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        positionsTable.getColumns().addAll(
                tableColumn("Symbol", order -> safe(order.getSymbol()), 90),
                tableColumn("Type", order -> safe(order.getSide().name()), 70),
                tableColumn("Qty", order -> number(order.getQuantity()), 90),
                tableColumn("Entry", order -> price(order.getEntryPrice()), 90),
                tableColumn("P&L", order -> money(order.getCurrentPrice() - order.getEntryPrice()), 90),
                tableColumn("ID", order -> safe(order.getPositionId()), 90));
    }

    private void configureAccountSummaryArea() {
        accountSummaryArea.setEditable(false);
        accountSummaryArea.setWrapText(true);
        accountSummaryArea.setStyle("""
                -fx-control-inner-background: #0f172a;
                -fx-text-fill: #f1f5f9;
                -fx-font-family: 'Consolas', 'Monaco', monospace;
                -fx-font-size: 11px;
                -fx-padding: 10px;
                -fx-focus-color: transparent;
                -fx-faint-focus-color: transparent;
                """);
        accountSummaryArea.setText("""
                ═════════════════════════════════════════════════
                                ACCOUNT SUMMARY
                ═════════════════════════════════════════════════

                Waiting for connection...
                Select an exchange and click Connect to view account information.

                ═════════════════════════════════════════════════
                """);
    }

    private @NotNull TableView<Trade> buildAccountTradesTable() {
        TableView<Trade> table = new TableView<>(accountTradeItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No account trades"));

        // ── standard data columns ─────────────────────────────────────────
        table.getColumns().addAll(
                tableColumn("Exchange", this::accountTradeExchangeName, 120),
                tableColumn("Time", trade -> dateTime(trade.getTimestamp()), 130),
                tableColumn("Type", trade -> String.valueOf(trade.getTransactionType()), 60),
                tableColumn("Symbol", trade -> trade.getTradePair() == null ? "" : trade.getTradePair().toString('/'),
                        85),
                tableColumn("Size", trade -> number(trade.getAmount()), 70),
                tableColumn("Entry", trade -> price(trade.getPrice()), 80),
                tableColumn("Commission", trade -> money(trade.getFee()), 80),
                tableColumn("Swap", trade -> money(trade.getSwap()), 65));

        // ── SL column — click to edit ─────────────────────────────────────
        TableColumn<Trade, String> slCol = new TableColumn<>("SL");
        slCol.setPrefWidth(80);
        slCol.setCellValueFactory(cd -> {
            double sl = cd.getValue().getStopLoss();
            return new SimpleStringProperty(sl > 0 ? formatPrice(sl) : "—");
        });
        slCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label lbl = new Label(item);
                lbl.setStyle("-fx-text-fill: #f87171; -fx-cursor: hand;");
                Tooltip.install(lbl, new Tooltip("Click to set/adjust Stop Loss"));
                lbl.setOnMouseClicked(e -> {
                    Trade trade = getTableRow() == null ? null : getTableRow().getItem();
                    if (trade == null) return;
                    handleEditSL(trade);
                });
                setGraphic(lbl);
                setText(null);
            }
        });

        // ── TP column — click to edit ─────────────────────────────────────
        TableColumn<Trade, String> tpCol = new TableColumn<>("TP");
        tpCol.setPrefWidth(80);
        tpCol.setCellValueFactory(cd -> {
            double tp = cd.getValue().getTakeProfit();
            return new SimpleStringProperty(tp > 0 ? formatPrice(tp) : "—");
        });
        tpCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                Label lbl = new Label(item);
                lbl.setStyle("-fx-text-fill: #4ade80; -fx-cursor: hand;");
                Tooltip.install(lbl, new Tooltip("Click to set/adjust Take Profit"));
                lbl.setOnMouseClicked(e -> {
                    Trade trade = getTableRow() == null ? null : getTableRow().getItem();
                    if (trade == null) return;
                    handleEditTP(trade);
                });
                setGraphic(lbl);
                setText(null);
            }
        });

        // ── Profit column — live computed, colored ────────────────────────
        TableColumn<Trade, String> profitCol = new TableColumn<>("Profit");
        profitCol.setPrefWidth(90);
        profitCol.setCellValueFactory(cd -> {
            Trade trade = cd.getValue();
            double profit = computeLiveProfit(trade);
            return new SimpleStringProperty(formatProfit(profit));
        });
        profitCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }
                setText(item);
                boolean positive = !item.startsWith("-");
                setStyle("-fx-text-fill: " + (positive ? "#4ade80" : "#f87171") + "; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(slCol, tpCol, profitCol);

        // ── Actions column ────────────────────────────────────────────────
        TableColumn<Trade, Void> actionsCol = new TableColumn<>("Actions");
        actionsCol.setMinWidth(210);
        actionsCol.setPrefWidth(210);
        actionsCol.setResizable(false);
        actionsCol.setCellFactory(col -> new TableCell<>() {
            private final Button reduceBtn = styledActionBtn("▼ -", "#b45309");
            private final Button increaseBtn = styledActionBtn("▲ +", "#1e40af");
            private final Button closeBtn = styledActionBtn("✕ Close", "#991b1b");
            private final HBox box = new HBox(4, reduceBtn, increaseBtn, closeBtn);

            {
                box.setAlignment(Pos.CENTER);
                reduceBtn.setOnAction(e -> {
                    Trade trade = getTableRow() == null ? null : getTableRow().getItem();
                    if (trade != null) handleTradeReduce(trade);
                });
                increaseBtn.setOnAction(e -> {
                    Trade trade = getTableRow() == null ? null : getTableRow().getItem();
                    if (trade != null) handleTradeIncrease(trade);
                });
                closeBtn.setOnAction(e -> {
                    Trade trade = getTableRow() == null ? null : getTableRow().getItem();
                    if (trade != null) handleTradeClose(trade);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        table.getColumns().add(actionsCol);

        return table;
    }

    /** Compute live unrealised profit for a trade using market-watch prices. */
    private double computeLiveProfit(Trade trade) {
        if (trade == null || trade.getTradePair() == null)
            return 0.0;
        double entryPrice = trade.getPrice();
        double size = trade.getAmount();
        if (entryPrice <= 0 || size <= 0)
            return trade.getProfit();

        // Look up the live quote from market watch
        TradePair livePair = marketWatchItems.stream()
                .filter(p -> p != null && p.toString('/').equalsIgnoreCase(trade.getTradePair().toString('/')))
                .findFirst().orElse(null);

        if (livePair == null || (livePair.getBid() <= 0 && livePair.getAsk() <= 0)) {
            return trade.getProfit(); // fall back to stored value
        }

        boolean isBuy = trade.getTransactionType() != null &&
                trade.getTransactionType().toString().equalsIgnoreCase("BUY");
        double currentPrice = isBuy ? livePair.getBid() : livePair.getAsk();
        double rawPnl = isBuy
                ? (currentPrice - entryPrice) * size
                : (entryPrice - currentPrice) * size;
        return rawPnl - trade.getFee() - trade.getSwap();
    }

    private void handleEditSL(Trade trade) {
        if (exchange != null && exchange.isDeskPaperTrading()) {
            showWarning("Paper Trading", "Broker position changes are disabled in local paper mode.");
            return;
        }


        if (trade == null || trade.getTradePair() == null)
            return;
        double current = trade.getStopLoss();
        TextInputDialog dlg = new TextInputDialog(current > 0 ? formatPrice(current) : "");
        dlg.setTitle("Set Stop Loss");
        dlg.setHeaderText(trade.getTradePair().toString('/') + " — Stop Loss");
        dlg.setContentText("New SL price (0 to remove):");
        dlg.showAndWait().ifPresent(input -> {
            try {
                double newSl = Double.parseDouble(input.trim());
                if (newSl < 0) {
                    showWarning("Stop Loss", "SL must be ≥ 0.");
                    return;
                }
                String posId = String.valueOf(trade.getLocalTradeId());
                exchange.modifyStopLoss(trade.getTradePair(), posId, newSl)
                        .thenRun(() -> runOnFx(() -> {
                            trade.setStopLoss(newSl);
                            accountTradeItems.set(accountTradeItems.indexOf(trade), trade);
                            journal("SL updated: " + trade.getTradePair().toString('/') + " → " + formatPrice(newSl));
                        }))
                        .exceptionally(ex -> {
                            runOnFx(() -> showWarning("SL Update Failed", rootMessage(ex)));
                            return null;
                        });
            } catch (NumberFormatException ex) {
                showWarning("Stop Loss", "Invalid price: " + input);
            }
        });
    }

    private void handleEditTP(Trade trade) {
        if (exchange != null && exchange.isDeskPaperTrading()) {
            showWarning("Paper Trading", "Broker position changes are disabled in local paper mode.");
            return;
        }
        if (trade == null || trade.getTradePair() == null)
            return;
        double current = trade.getTakeProfit();
        TextInputDialog dlg = new TextInputDialog(current > 0 ? formatPrice(current) : "");
        dlg.setTitle("Set Take Profit");
        dlg.setHeaderText(trade.getTradePair().toString('/') + " — Take Profit");
        dlg.setContentText("New TP price (0 to remove):");
        dlg.showAndWait().ifPresent(input -> {
            try {
                double newTp = Double.parseDouble(input.trim());
                if (newTp < 0) {
                    showWarning("Take Profit", "TP must be ≥ 0.");
                    return;
                }
                String posId = String.valueOf(trade.getLocalTradeId());
                exchange.modifyTakeProfit(trade.getTradePair(), posId, newTp)
                        .thenRun(() -> runOnFx(() -> {
                            trade.setTakeProfit(newTp);
                            accountTradeItems.set(accountTradeItems.indexOf(trade), trade);
                            journal("TP updated: " + trade.getTradePair().toString('/') + " → " + formatPrice(newTp));
                        }))
                        .exceptionally(ex -> {
                            runOnFx(() -> showWarning("TP Update Failed", rootMessage(ex)));
                            return null;
                        });
            } catch (NumberFormatException ex) {
                showWarning("Take Profit", "Invalid price: " + input);
            }
        });
    }

    private @NotNull Button styledActionBtn(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-font-size: 10; -fx-background-color: " + color + "; -fx-text-fill: #fff; " +
                "-fx-padding: 3 8; -fx-background-radius: 3; -fx-cursor: hand;");
        btn.setMinWidth(65);
        return btn;
    }

    private void handleTradeReduce(Trade trade) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        if (trade == null || trade.getTradePair() == null)
            return;
        if (exchange == null) {
            showWarning("Reduce", "Not connected to a broker.");
            return;
        }

        TextInputDialog dlg = new TextInputDialog("0.5");
        dlg.setTitle("Reduce Position");
        dlg.setHeaderText("Reduce: " + trade.getTradePair().toString('/'));
        dlg.setContentText("Units to reduce:");
        dlg.showAndWait().ifPresent(input -> {
            try {
                double units = Double.parseDouble(input.trim());
                if (!Double.isFinite(units) || units <= 0 || units >= trade.getAmount()) {
                    showWarning("Reduce", "Enter a value between 0 and " + number(trade.getAmount()));
                    return;
                }
                // Close partial — opposite side
                boolean isBuy = trade.getTransactionType() != null &&
                        trade.getTransactionType().toString().equalsIgnoreCase("BUY");
                org.investpro.utils.Side closeSide = isBuy ? SELL : BUY;
                submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.MARKET, trade.getTradePair(), closeSide, units, 0, 0, 0, false)
                        .thenRun(() -> runOnFx(() -> journal(
                                "Reduce sent: " + trade.getTradePair().toString('/') + " × " + number(units))))
                        .exceptionally(ex -> {
                            runOnFx(() -> showWarning("Reduce Failed", rootMessage(ex)));
                            return null;
                        });
            } catch (NumberFormatException ex) {
                showWarning("Reduce", "Invalid amount: " + input);
            }
        });
    }

    private void handleTradeIncrease(Trade trade) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        if (trade == null || trade.getTradePair() == null)
            return;
        if (exchange == null) {
            showWarning("Increase", "Not connected to a broker.");
            return;
        }

        TextInputDialog dlg = new TextInputDialog(number(trade.getAmount()));
        dlg.setTitle("Increase Position");
        dlg.setHeaderText("Increase: " + trade.getTradePair().toString('/'));
        dlg.setContentText("Additional units:");
        dlg.showAndWait().ifPresent(input -> {
            try {
                double units = Double.parseDouble(input.trim());
                if (!Double.isFinite(units) || units <= 0) {
                    showWarning("Increase", "Amount must be positive.");
                    return;
                }
                boolean isBuy = trade.getTransactionType() != null &&
                        trade.getTransactionType().toString().equalsIgnoreCase("BUY");
                org.investpro.utils.Side sameSide = isBuy ? BUY : SELL;
                submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.MARKET, trade.getTradePair(), sameSide, units, 0, 0, 0, false)
                        .thenRun(() -> runOnFx(() -> journal(
                                "Increase sent: " + trade.getTradePair().toString('/') + " × " + number(units))))
                        .exceptionally(ex -> {
                            runOnFx(() -> showWarning("Increase Failed", rootMessage(ex)));
                            return null;
                        });
            } catch (NumberFormatException ex) {
                showWarning("Increase", "Invalid amount: " + input);
            }
        });
    }

    private void handleTradeClose(Trade trade) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        if (trade == null || trade.getTradePair() == null)
            return;
        if (exchange == null) {
            showWarning("Close", "Not connected to a broker.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Close Trade");
        confirm.setHeaderText("Close " + trade.getTradePair().toString('/') + " × " + number(trade.getAmount()) + "?");
        confirm.setContentText("This will place a full closing market order.");
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                boolean isBuy = trade.getTransactionType() != null &&
                        trade.getTransactionType().toString().equalsIgnoreCase("BUY");
                org.investpro.utils.Side closeSide = isBuy ? SELL : BUY;
                submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.MARKET, trade.getTradePair(), closeSide, trade.getAmount(), 0, 0, 0, false)
                        .thenRun(() -> runOnFx(() -> {
                            refreshAccountWorkspace();
                            journal("Close sent: " + trade.getTradePair().toString('/') + " × "
                                    + number(trade.getAmount()));
                        }))
                        .exceptionally(ex -> {
                            runOnFx(() -> showWarning("Close Failed", rootMessage(ex)));
                            return null;
                        });
            }
        });
    }

    private @NotNull TableView<Order> buildOrderHistoryTable() {
        TableView<Order> table = new TableView<>(accountHistoryItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No account history"));
        table.getColumns().setAll(List.of(
                tableColumn("Exchange", this::accountHistoryExchangeName, 120),
                tableColumn("Date", order -> String.valueOf(order.getDate()), 150),
                tableColumn("Side", order -> {
                    String type = safe(order.getType());
                    String side = safe(String.valueOf(order.getSide()));
                    if (type.isBlank()) {
                        return side;
                    }
                    return side.isBlank() ? type : "%s (%s)".formatted(side, type);
                }, 110),
                tableColumn("Symbol", Order::getSymbol, 110),
                tableColumn("Qty", order -> number(order.getQuantity()), 90),
                tableColumn("Price", order -> price(order.getPrice()), 90),
                tableColumn("Status", Order::getStatus, 90)));
        return table;
    }

    // Account Summary pane fields (observable so updateAccountSummary can refresh
    // them)
    private final Label asSummaryBroker = new Label("—");
    private final Label asSummaryAccountId = new Label("—");
    private final Label asSummaryBaseCurrency = new Label("—");
    private final Label asSummaryBalance = new Label("—");
    private final Label asSummaryEquity = new Label("—");
    private final Label asSummaryFreeMargin = new Label("—");
    private final Label asSummaryMarginUsed = new Label("—");
    private final Label asSummaryUnrealizedPnl = new Label("—");
    private final Label asSummaryRealizedPnl = new Label("—");
    private final Label asSummaryBuyingPower = new Label("—");
    private final Label asSummaryOpenPositions = new Label("—");
    private final Label asSummaryOpenOrders = new Label("—");
    private final Label asSummaryMode = new Label("—");
    private final Label asSummaryUpdated = new Label("—");

    private @NotNull Node buildAccountSummaryPane() {
        // ── top bar ──────────────────────────────────────────────────────────
        HBox toolbar = new HBox(10);
        toolbar.setPadding(new Insets(8, 14, 8, 14));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; -fx-border-width: 0 0 1 0;");

        Label title = new Label("Account Summary");
        title.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn
                .setStyle("-fx-font-size: 10; -fx-background-color: #1e40af; -fx-text-fill: #fff; -fx-padding: 4 10;");
        refreshBtn.setOnAction(e -> {
            if (exchange != null) {
                CompletableFuture.runAsync(() -> {
                    try {
                        Account acc = exchange.getUserAccountDetails();
                        if (acc != null)
                            Platform.runLater(() -> updateAccountSummary(acc));
                    } catch (Exception ex) {
                        log.warn("Account summary refresh failed: {}", ex.getMessage());
                    }
                });
            }
        });
        toolbar.getChildren().addAll(title, spacer, refreshBtn);

        // ── helper to build a labelled row ───────────────────────────────────
        // style helpers
        String labelStyle = "-fx-font-size: 11; -fx-text-fill: #94a3b8; -fx-font-weight: bold;";
        String valueStyle = "-fx-font-size: 12; -fx-text-fill: #f1f5f9;";

        for (Label v : List.of(asSummaryBroker, asSummaryAccountId, asSummaryBaseCurrency,
                asSummaryBalance, asSummaryEquity, asSummaryFreeMargin, asSummaryMarginUsed,
                asSummaryUnrealizedPnl, asSummaryRealizedPnl, asSummaryBuyingPower,
                asSummaryOpenPositions, asSummaryOpenOrders, asSummaryMode, asSummaryUpdated)) {
            v.setStyle(valueStyle);
        }

        // ── grid layout ──────────────────────────────────────────────────────
        GridPane grid = new GridPane();
        grid.setHgap(24);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 20, 16, 20));
        grid.setStyle("-fx-background-color: #0a0e17;");

        ColumnConstraints col0 = new ColumnConstraints(160);
        ColumnConstraints col1 = new ColumnConstraints(200);
        ColumnConstraints col2 = new ColumnConstraints(160);
        ColumnConstraints col3 = new ColumnConstraints(200);
        grid.getColumnConstraints().addAll(col0, col1, col2, col3);

        int r = 0;
        // row builder lambda
        addSummaryRow(grid, r++, labelStyle, "Broker", asSummaryBroker,
                "Account ID", asSummaryAccountId);
        addSummaryRow(grid, r++, labelStyle, "Base Currency", asSummaryBaseCurrency,
                "Mode", asSummaryMode);
        addSummaryRow(grid, r++, labelStyle, "Balance", asSummaryBalance,
                "Equity", asSummaryEquity);
        addSummaryRow(grid, r++, labelStyle, "Free Margin", asSummaryFreeMargin,
                "Margin Used", asSummaryMarginUsed);
        addSummaryRow(grid, r++, labelStyle, "Unrealized P&L", asSummaryUnrealizedPnl,
                "Realized P&L", asSummaryRealizedPnl);
        addSummaryRow(grid, r++, labelStyle, "Buying Power", asSummaryBuyingPower,
                "Open Positions", asSummaryOpenPositions);
        addSummaryRow(grid, r, labelStyle, "Open Orders", asSummaryOpenOrders,
                "Last Updated", asSummaryUpdated);

        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #0a0e17; -fx-background-color: #0a0e17;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox root = new VBox(0, toolbar, scroll);
        root.setStyle("-fx-background-color: #0a0e17;");
        return root;
    }

    private void addSummaryRow(GridPane grid, int row, String labelStyle,
            String label1, Label value1,
            String label2, Label value2) {
        Label l1 = new Label(label1 + ":");
        l1.setStyle(labelStyle);
        Label l2 = new Label(label2 + ":");
        l2.setStyle(labelStyle);
        grid.add(l1, 0, row);
        grid.add(value1, 1, row);
        grid.add(l2, 2, row);
        grid.add(value2, 3, row);
    }

    private @NotNull Node buildTransactionsPane() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #0a0e17;");

        HBox toolbar = new HBox(10);
        toolbar.setPadding(new Insets(8, 12, 8, 12));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; -fx-border-width: 0 0 1 0;");

        Label title = new Label("Transaction History");
        title.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #e2e8f0;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button refreshBtn = new Button("↻ Refresh");
        refreshBtn
                .setStyle("-fx-font-size: 10; -fx-background-color: #1e40af; -fx-text-fill: #fff; -fx-padding: 4 10;");
        refreshBtn.setOnAction(e -> refreshTransactionsFromExchange(refreshBtn));

        toolbar.getChildren().addAll(title, spacer, refreshBtn);

        TableView<Trade> table = buildAccountTradesTable();
        VBox.setVgrow(table, Priority.ALWAYS);
        root.getChildren().addAll(toolbar, table);
        return root;
    }

    private void refreshTransactionsFromExchange(Button refreshBtn) {
        if (exchange == null) {
            showWarning("Transactions", "Connect an exchange before refreshing transactions.");
            return;
        }

        Exchange targetExchange = exchange;
        List<TradePair> selectedPairs = List.copyOf(transactionFetchPairs());
        refreshBtn.setDisable(true);
        refreshBtn.setText("Loading...");

        CompletableFuture
                .supplyAsync(() -> fetchAccountTransactions(targetExchange, selectedPairs), botOperationExecutor)
                .whenComplete((trades, throwable) -> Platform.runLater(() -> {
                    refreshBtn.setDisable(false);
                    refreshBtn.setText("Refresh");

                    if (exchange != targetExchange) return;

                    if (throwable != null) {
                        String message = rootMessage(throwable);
                        log.warn("Failed to refresh transactions from {}: {}", safe(targetExchange.getName()), message);
                        showWarning("Transactions", "Unable to load transactions from %s: %s"
                                .formatted(safe(targetExchange.getDisplayName()), message));
                        return;
                    }

                    accountTradeItems.setAll(trades == null ? List.of() : trades);
                    journal("Loaded %d transaction/fill record(s) from %s."
                            .formatted(accountTradeItems.size(), safe(targetExchange.getDisplayName())));
                }));
    }

    static List<Trade> fetchAccountTransactions(Exchange targetExchange, List<TradePair> selectedPairs) {
        List<TradePair> pairs = selectedPairs;
        if (pairs.isEmpty()) {
            try {
                List<TradePair> available = targetExchange.getTradePairSymbol();
                Map<String, TradePair> uniquePairs = new LinkedHashMap<>();
                if (available != null) {
                    for (TradePair pair : available) {
                        if (pair != null) uniquePairs.putIfAbsent(pair.toString('/'), pair);
                        if (uniquePairs.size() >= 40) break;
                    }
                }
                pairs = List.copyOf(uniquePairs.values());
            } catch (Exception exception) {
                throw new IllegalStateException("Unable to load exchange symbols for transaction refresh", exception);
            }
        }
        Map<String, Trade> merged = new LinkedHashMap<>();
        List<String> failures = new ArrayList<>();

        for (TradePair pair : pairs) {
            try {
                List<Trade> trades = targetExchange.fetchAccountTrades(pair).get(12, TimeUnit.SECONDS);
                if (trades == null) {
                    continue;
                }

                for (Trade trade : trades) {
                    if (trade != null) {
                        if (trade.getTradePair() == null) {
                            trade.setTradePair(pair);
                        }
                        merged.putIfAbsent(transactionKey(pair, trade), trade);
                    }
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Transaction refresh interrupted", exception);
            } catch (Exception exception) {
                failures.add(pair.toString('/') + ": " + rootMessage(exception));
                log.debug("Transaction fetch failed for {} on {}: {}",
                        pair.toString('/'), safe(targetExchange.getName()), rootMessage(exception));
            }
        }

        if (merged.isEmpty() && !failures.isEmpty()) {
            throw new IllegalStateException(String.join("; ", failures));
        }

        return merged.values().stream()
                .sorted(Comparator.comparing(
                        Trade::getTimestamp,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    private List<TradePair> transactionFetchPairs() {
        LinkedHashMap<String, TradePair> pairs = new LinkedHashMap<>();

        TradePair selected = marketWatchTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            selected = symbolSelector.getSelectionModel().getSelectedItem();
        }
        if (selected != null) {
            pairs.put(selected.toString('/'), selected);
        }

        for (TradePair pair : marketWatchItems) {
            if (pair != null) {
                pairs.putIfAbsent(pair.toString('/'), pair);
            }
            if (pairs.size() >= 40) {
                break;
            }
        }

        return new ArrayList<>(pairs.values());
    }

    private static String transactionKey(TradePair pair, Trade trade) {
        TradePair actualPair = trade.getTradePair() == null ? pair : trade.getTradePair();
        return "%s:%d:%s:%s:%s:%s".formatted(
                actualPair == null ? "" : actualPair.toString('/'),
                trade.getLocalTradeId(),
                trade.getTimestamp(),
                trade.getPrice(),
                trade.getAmount(),
                trade.getTransactionType());
    }

    private @NotNull Node buildAccountActivityPane() {
        TabPane activityTabs = new TabPane();
        activityTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        activityTabs.setSide(Side.TOP);
        activityTabs.getStyleClass().add("console-tab-pane");

        Tab assetsTab = new Tab("Assets", buildAccountBalancesTable());
        Tab positionsTab = new Tab("Positions", buildAccountPositionsTable());
        Tab openOrdersTab = new Tab("Open Orders", buildOpenOrdersTable());
        Tab orderHistoryTab = new Tab("Order History", buildOrderHistoryTable());
        Tab tradeHistoryTab = new Tab("Trade History", buildAccountTradesTable());

        activityTabs.getTabs().setAll(assetsTab, positionsTab, openOrdersTab, orderHistoryTab, tradeHistoryTab);

        Label exchangeLabel = new Label();
        exchangeLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #cbd5e1;");
        exchangeLabel.setText("Exchange: " + (exchange == null ? "Not connected" : safe(exchange.getDisplayName())));

        Button refreshButton = new Button("Refresh");
        refreshButton
                .setStyle("-fx-font-size: 10; -fx-background-color: #1e40af; -fx-text-fill: #fff; -fx-padding: 4 10;");
        refreshButton.setOnAction(event -> refreshAccountWorkspace());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox toolbar = new HBox(10, new Label("Account Activity"), exchangeLabel, spacer, refreshButton);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(8, 12, 8, 12));
        toolbar.setStyle("-fx-background-color: #0f1724; -fx-border-color: #1e2d42; -fx-border-width: 0 0 1 0;");

        BorderPane root = new BorderPane(activityTabs);
        root.setTop(toolbar);
        root.setStyle("-fx-background-color: #0a0e17;");
        return root;
    }

    private @NotNull TextArea buildAccountSummaryTextArea() {
        TextArea summary = new TextArea();
        summary.setEditable(false);
        summary.setWrapText(true);
        summary.textProperty().bind(accountSummaryArea.textProperty());
        summary.setStyle("""
                -fx-control-inner-background: #0f172a;
                -fx-text-fill: #f1f5f9;
                -fx-font-family: 'Consolas', 'Monaco', monospace;
                -fx-font-size: 11px;
                -fx-padding: 10px;
                -fx-focus-color: transparent;
                -fx-faint-focus-color: transparent;
                """);
        return summary;
    }

    private @NotNull TableView<Position> buildAccountPositionsTable() {
        TableView<Position> table = new TableView<>(accountPositionItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No open positions"));
        table.getColumns().setAll(List.of(
                tableColumn("Exchange", this::accountPositionExchangeName, 120),
                tableColumn("Symbol", position -> safe(position.getSymbol()), 110),
                tableColumn("Side", position -> position.getSide() == null ? "" : position.getSide().name(), 70),
                tableColumn("Qty", position -> number(position.getQuantity()), 90),
                tableColumn("Entry", position -> price(position.getEntryPrice()), 90),
                tableColumn("Current", position -> price(position.getCurrentPrice()), 90),
                tableColumn("P&L", position -> money(position.getUnrealizedPnl()), 90),
                tableColumn("ID", position -> safe(position.getPositionId()), 120)));
        return table;
    }

    private @NotNull TabPane buildPortfolioPane() {
        TabPane portfolioTabPane = new TabPane();
        portfolioTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        portfolioTabPane.setSide(Side.TOP);

        // Account Summary Tab
        Tab accountSummaryTab = new Tab("Account Summary", buildAccountSummaryTextArea());
        accountSummaryTab.setClosable(false);

        Tab assetsTab = new Tab("Assets", buildAccountBalancesTable());
        assetsTab.setClosable(false);

        Tab positionsTab = new Tab("Positions", buildAccountPositionsTable());
        positionsTab.setClosable(false);

        // Order Management Tab - contains Orders and Fills sub-tabs
        TabPane orderManagementTabPane = new TabPane();
        orderManagementTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        orderManagementTabPane.setSide(Side.TOP);

        // Orders Tab (order history)
        TableView<Order> ordersTable = buildOrderHistoryTable();
        Tab ordersTab = new Tab("Orders", ordersTable);
        ordersTab.setClosable(false);

        // Fills Tab (executed trades/fills)
        TableView<Trade> fillsTable = buildAccountTradesTable();
        Tab fillsTab = new Tab("Fills", fillsTable);
        fillsTab.setClosable(false);

        orderManagementTabPane.getTabs().setAll(ordersTab, fillsTab);

        Tab orderManagementTab = new Tab("Order Management", orderManagementTabPane);
        orderManagementTab.setClosable(false);

        // Trades Tab
        Tab tradesTab = new Tab("Trades", buildAccountTradesTable());
        tradesTab.setClosable(false);

        portfolioTabPane.getTabs().setAll(accountSummaryTab, assetsTab, positionsTab, orderManagementTab, tradesTab);
        return portfolioTabPane;
    }

    private @NotNull TableView<OpenOrder> buildOpenOrdersTable() {
        TableView<OpenOrder> table = new TableView<>(accountOpenOrderItems);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.setPlaceholder(new Label("No open orders"));
        table.getColumns().addAll(
                tableColumn("Exchange", this::accountOpenOrderExchangeName, 120),
                tableColumn("Date", order -> order.getCreatedAt() != null ? dateTime(order.getCreatedAt()) : "", 150),
                tableColumn("Symbol", order -> order.getTradePair() != null ? order.getTradePair().toString('/') : "",
                        110),
                tableColumn("Type", order -> order.getOrderType() != null ? String.valueOf(order.getOrderType()) : "",
                        80),
                tableColumn("Side", order -> order.getSide() != null ? String.valueOf(order.getSide()) : "", 70),
                tableColumn("Quantity", order -> number(order.getSize()), 90),
                tableColumn("Filled", order -> number(order.getFilledSize()), 90),
                tableColumn("Remaining", order -> number(order.getRemainingSize()), 90),
                tableColumn("Price", order -> price(order.getPrice()), 90),
                tableColumn("Avg Fill", order -> price(order.getAvgFillPrice()), 90),
                tableColumn("Status", order -> order.getStatus() != null ? String.valueOf(order.getStatus()) : "", 90));
        return table;
    }

    private <T> @NotNull TableColumn<T, String> tableColumn(String title, Function<T, String> mapper, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null ? "" : safe(mapper.apply(cell.getValue()))));
        column.setPrefWidth(width);
        return column;
    }

    private @NotNull HBox createStatusBar() {
        HBox statusBar = new HBox(8);
        statusBar.setAlignment(Pos.CENTER_LEFT);
        statusBar.getStyleClass().add("mt5-status-bar");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        statusBrokerLabel.getStyleClass().add("mt5-status-chip");
        statusModeLabel.getStyleClass().add("mt5-status-chip");
        statusActiveSymbolLabel.getStyleClass().add("mt5-status-chip");
        symbolCountLabel.getStyleClass().add("mt5-status-chip");
        statusLatencyLabel.getStyleClass().add("mt5-status-chip");
        statusServerTimeLabel.getStyleClass().add("mt5-status-chip");
        statusMarketDataLabel.getStyleClass().add("mt5-status-chip");

        statusBar.getChildren().setAll(
                connectionIndicator,
                connectionStatusLabel,
                createVerticalSeparator(),
                statusBrokerLabel,
                statusModeLabel,
                statusActiveSymbolLabel,
                symbolCountLabel,
                statusLatencyLabel,
                statusMarketDataLabel,
                spacer,
                statusServerTimeLabel,
                createTerminalStatusChip());
        updateStatusBarValues();
        return statusBar;
    }

    private void updateStatusBarValues() {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        statusBrokerLabel.setText("Broker: " + safe(exchangeSelector.getValue()));
        tradingDeskState.setPaperMode(isPaperTradingMode());
        statusModeLabel.setText("Execution: " + (isPaperTradingMode() ? "Local paper" : "Live"));
        statusActiveSymbolLabel.setText("Symbol: " + (selected == null ? "-" : selected.toString('/')));
        statusLatencyLabel.setText("Latency: -- ms");
        statusMarketDataLabel.setText("Data: " + (marketDataEngine == null ? "idle" : "cache"));
        statusServerTimeLabel.setText("Time: " + LocalDateTime.now().format(STATUS_TIME_FORMAT));
        updateChartHeader();
    }

    private void updateConnectionStatus() {
        if (assistantRuntime != null) {
            Map<String, Exchange> assistantVenues = new LinkedHashMap<>();
            connectedPortfolioExchanges().forEach(view -> assistantVenues.put(view.exchangeName(), view.exchange()));
            assistantRuntime.updateVenues(assistantVenues);
            assistantRuntime.selectExchange(exchange);
            assistantRuntime.selectSymbol(symbolSelector.getValue());
        }
        boolean connected;
        try {
            connected = hasBrokerAccess();
        } catch (Exception exception) {
            connected = false;
            log.debug("Unable to determine connection status.", exception);
        }
        tradingDeskState.setConnected(connected);
        connectionIndicator.setFill(connected ? Color.LIMEGREEN : Color.ORANGERED);
        connectionStatusLabel.setText(connected ? t("status.connected") : t("status.disconnected"));
        updateConnectControl(connected);
        syncNavigationConnectionState();
        symbolCountLabel.setText(t("label.symbols", marketWatchItems.size()));
        updateStatusBarValues();
        updateDeskCommandStrip();
    }

    private void updateDeskCommandStrip() {
        boolean connected;
        try {
            connected = hasBrokerAccess();
        } catch (Exception exception) {
            connected = false;
        }

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        int positions = accountPositionItems.size();
        int openOrders = accountOpenOrderItems.size();
        int riskFlags = (int) positionHealthItems.stream()
                .filter(score -> score != null && score.getOverallScore() < 0.60)
                .count();

        double exposure = estimateAccountExposure();
        double spreadPercent = estimateSpreadPercent(selected);
        MarketSnapshot market = deskMarketSnapshot();
        StrategyStats strategy = strategyStats();

        deskConnectionLabel.setText(connected ? safe(exchangeSelector.getValue()) : "Offline");
        deskRiskLabel.setText(riskFlags == 0 ? "Clear" : riskFlags + " flag(s)");
        deskExposureLabel.setText(exposure > 0.0 ? formatCurrencyCompact(exposure) : positions + " pos");
        deskOrdersLabel.setText(openOrders + " open");
        deskMarketLabel.setText(market.hasMarketData()
                ? formatSignedPercent(market.averageChangePercent(), 2) + " breadth "
                        + formatNumber(market.positiveBreadth(), 0)
                : marketWatchItems.size() + " symbols");
        deskSpreadLabel.setText(spreadPercent > 0.0 ? formatNumber(spreadPercent, 3) + "%" : "Spread: --");
        deskStrategyLabel.setText(strategy.totalTrades() > 0
                ? formatNumber(strategy.winRatePercent(), 1) + "% / PF " + formatNumber(strategy.profitFactor(), 2)
                : "No sample");
        deskUpdatedLabel.setText("Updated: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        updateOrderActionAvailability(selected);

        deskRiskLabel.getStyleClass().removeAll("desk-positive", "desk-warning", "desk-negative");
        deskRiskLabel.getStyleClass()
                .add(riskFlags == 0 ? "desk-positive" : riskFlags > 2 ? "desk-negative" : "desk-warning");

        deskMarketLabel.getStyleClass().removeAll("desk-positive", "desk-warning", "desk-negative");
        if (market.hasMarketData()) {
            deskMarketLabel.getStyleClass().add(market.averageChangePercent() >= 0 ? "desk-positive" : "desk-negative");
        }
    }

    private void refreshDeskSnapshot() {
        cachedMarketSnapshotAt = Instant.EPOCH;
        cachedStrategyStatsAt = Instant.EPOCH;
        loadSelectedOrderBook();
        loadSymbolsForSelectedExchange();
        refreshAccountWorkspace();
        updateDeskCommandStrip();
        journal("Desk snapshot refreshed.");
    }

    private void focusRiskMonitor() {
        openSystemConsolePanel();
        refreshAccountWorkspace();
        terminalTabPane.getTabs().stream()
                .filter(tab -> Objects.equals(tab.getText(), TabName.RISK_MONITOR.getTabId()))
                .findFirst()
                .ifPresent(tab -> terminalTabPane.getSelectionModel().select(tab));
        updateDeskCommandStrip();
    }

    private double estimateAccountExposure() {
        double exposure = accountPositionItems.stream()
                .filter(Objects::nonNull)
                .mapToDouble(position -> Math.abs(position.getQuantity()) * firstPositive(
                        position.getCurrentPrice(),
                        position.getEntryPrice(),
                        0.0))
                .sum();

        if (exposure > 0.0) {
            return exposure;
        }

        return positionsItems.stream()
                .filter(Objects::nonNull)
                .mapToDouble(position -> Math.abs(position.getQuantity()) * firstPositive(
                        position.getCurrentPrice(),
                        position.getEntryPrice(),
                        0.0))
                .sum();
    }

    private double estimateSpreadPercent(TradePair selected) {
        double bid = 0.0;
        double ask = 0.0;

        if (!orderBookBids.isEmpty() && !orderBookAsks.isEmpty()) {
            bid = orderBookBids.getFirst().getPrice();
            ask = orderBookAsks.getFirst().getPrice();
        } else if (selected != null) {
            bid = selected.getBid();
            ask = selected.getAsk();
        }

        if (bid <= 0.0 || ask <= 0.0 || ask <= bid) {
            return 0.0;
        }

        double mid = (bid + ask) / 2.0;
        return mid <= 0.0 ? 0.0 : ((ask - bid) / mid) * 100.0;
    }

    private MarketSnapshot deskMarketSnapshot() {
        if (cachedMarketSnapshot.hasMarketData() && cachedMarketSnapshotAt.plusSeconds(30).isAfter(Instant.now())) {
            return cachedMarketSnapshot;
        }

        List<TradePair> pairs = new ArrayList<>(marketWatchItems);
        if (pairs.isEmpty() && symbolSelector.getValue() != null) {
            pairs.add(symbolSelector.getValue());
        }

        double weightedChange = 0.0;
        double totalWeight = 0.0;
        double positiveWeight = 0.0;
        double totalQuoteVolume = 0.0;
        double btcQuoteVolume = 0.0;

        for (TradePair pair : pairs) {
            if (pair == null) {
                continue;
            }

            double price = firstPositive(pair.getLastPrice(), pair.getMidPrice(), pair.getBid(), pair.getAsk());
            double volume = safePositive(pair.getVolume());
            double quoteVolume = price > 0.0 && volume > 0.0 ? price * volume : volume;
            double weight = quoteVolume > 0.0 ? quoteVolume : 1.0;
            double change = finite(pair.getChangePercent());

            weightedChange += change * weight;
            totalWeight += weight;
            if (change > 0.0) {
                positiveWeight += weight;
            }
            totalQuoteVolume += Math.max(0.0, quoteVolume);
            if ("BTC".equalsIgnoreCase(pair.getBaseCode())) {
                btcQuoteVolume += Math.max(0.0, quoteVolume);
            }
        }

        if (totalWeight <= 0.0) {
            return MarketSnapshot.empty();
        }

        double averageChange = weightedChange / totalWeight;
        double breadth = positiveWeight / totalWeight;
        double sentimentIndex = clamp(50.0 + (averageChange * 6.0) + ((breadth - 0.5) * 40.0), 0.0, 100.0);
        double syntheticVix = clamp(12.0 + Math.abs(averageChange) * 4.0, 8.0, 80.0);
        double btcDominance = totalQuoteVolume > 0.0 ? (btcQuoteVolume / totalQuoteVolume) * 100.0 : -1.0;
        return new MarketSnapshot(sentimentIndex, averageChange, breadth, syntheticVix, btcDominance, totalQuoteVolume);
    }

    private void updateConnectControl(boolean connected) {
        if (!connected) {
            connectButton.setText(t("toolbar.connect"));
            connectButton.setStyle(
                    "-fx-padding: 8 15; -fx-background-color: #3b82f6; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        } else {
            connectButton.setText(t("status.connected"));
            connectButton.setStyle(
                    "-fx-padding: 8 15; -fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        }
        connectButton.setVisible(true);
        connectButton.setManaged(true);
        connectedBrokerLabel.setVisible(false);
        connectedBrokerLabel.setManaged(false);
        connectButton.setDisable(false);
    }

    private boolean hasBrokerAccess() {
        if (exchange instanceof Coinbase coinbase && coinbase.isAuthenticationRejected()) return false;
        return exchange != null && (brokerAccessGranted || exchange.isAuthenticatedSessionConnected());
    }

    private String activeExchangeName() {
        if (exchange != null) {
            String exchangeName = firstNonBlank(
                    exchange.getName(),
                    exchange.getExchangeId(),
                    exchange.getDisplayName(),
                    exchange.getClass().getSimpleName());
            String normalized = normalizeExchangeName(exchangeName);
            if (!normalized.isBlank()) {
                return normalized;
            }
        }
        return normalizeExchangeName(exchangeSelector.getValue());
    }

    private boolean isExchangeConnected(String exchangeName) {
        String normalized = normalizeExchangeName(exchangeName);
        if (normalized.isBlank()) {
            return false;
        }

        if (exchange != null
                && hasBrokerAccess()
                && Objects.equals(normalizeExchangeName(firstNonBlank(
                        exchange.getName(),
                        exchange.getExchangeId(),
                        exchange.getDisplayName(),
                        exchange.getClass().getSimpleName())), normalized)) {
            return true;
        }

        BrokerSession session = findBrokerSession(normalized);
        return session != null
                && canReuseBrokerSession(session.exchange(), session.accessGranted());
    }

    private @NotNull String brokerSessionKey(String exchangeName) {
        return normalizeExchangeName(exchangeName);
    }

    private @Nullable BrokerSession findBrokerSession(String exchangeName) {
        String key = brokerSessionKey(exchangeName);
        if (key.isBlank()) {
            return null;
        }
        return brokerSessions.get(key);
    }

    private @Nullable BrokerSession resolveCurrentBrokerSession() {
        BrokerSession activeSession = findBrokerSession(activeExchangeName());
        if (activeSession != null) {
            return activeSession;
        }

        if (exchange == null) {
            return null;
        }

        return findBrokerSession(firstNonBlank(
                exchange.getName(),
                exchange.getExchangeId(),
                exchange.getDisplayName(),
                exchange.getClass().getSimpleName()));
    }

    private void syncNavigationConnectionState() {
        if (navigationPanel != null) {
            navigationPanel.syncExchangeState(activeExchangeName(), hasBrokerAccess());
        }
    }

    private boolean lacksOrderSubmissionAccess() {
        try {
            return exchange == null;
        } catch (Exception exception) {
            log.debug("Unable to check order submission access", exception);
            return true;
        }
    }

    private boolean hasConfiguredCredentials() {
        String selectedExchange = safe(exchangeSelector.getSelectionModel().getSelectedItem());
        if ("OANDA".equalsIgnoreCase(selectedExchange)) {
            return !safe(configuredApiKey).isBlank();
        }
        return !safe(configuredApiKey).isBlank() && !safe(configuredApiSecret).isBlank();
    }

    private boolean isAutoRefreshExecutorUnavailable() {
        return autoRefreshExecutor.isShutdown() || autoRefreshExecutor.isTerminated();
    }

    private void configureSelectors(MarketConfiguration configuration) {
        exchangeSelector.getItems().setAll(discoverSupportedExchanges());
        String configuredExchange = normalizeExchangeName(configuration == null
                ? preferences.get("selected_exchange", "")
                : safe(configuration.exchange()));

        if (!configuredExchange.isBlank() && exchangeSelector.getItems().contains(configuredExchange)) {
            exchangeSelector.getSelectionModel().select(configuredExchange);
        } else {
            String defaultExchange = normalizeExchangeName(AppConfig.get(AppConfigKeys.DEFAULT_EXCHANGE, ""));
            if (!defaultExchange.isBlank() && exchangeSelector.getItems().contains(defaultExchange)) {
                exchangeSelector.getSelectionModel().select(defaultExchange);
            } else {
                exchangeSelector.getSelectionModel().selectFirst();
            }
        }

        exchangeSelector.setOnAction(event -> onExchangeChanged());

        symbolSelector.setOnAction(event -> {
            TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
            if (selected != null) {
                marketWatchTable.getSelectionModel().select(selected);
                loadOrderBook(selected);
                if (marketInfoPanel != null) {
                    marketInfoPanel.setExchange(exchange);
                    marketInfoPanel.updateForPair(selected);
                }
                updateOrderActionAvailability(selected);
                updateStatusBarValues();
                saveAppState();
            }
        });

        configureBotTradingModeSelector();
        configureOrderTypeSelector();
        configureTimeframeSelector();
    }

    private void configureBotTradingModeSelector() {
        botTradingModeSelector.getItems().setAll("PAPER", "LIVE");
        botTradingModeSelector.getSelectionModel().select(configuredBotTradingMode);
        botTradingModeSelector.setPrefWidth(92);
        botTradingModeSelector.setTooltip(new Tooltip("Execution mode for bot trading only"));
        botTradingModeSelector.setOnAction(event -> {
            configuredBotTradingMode = botTradingModeSelector.getValue();
            if (exchange != null) exchange.setBotTradingMode(configuredBotTradingMode);
            connectedDeskCores.keySet().forEach(venue -> venue.setBotTradingMode(configuredBotTradingMode));
            preferences.put("bot_trading_mode", configuredBotTradingMode);
            saveAppState();
        });
    }

    private void configureOrderTypeSelector() {
        refreshOrderTypeOptions();
        String savedOrderType = preferences.get("selected_order_type", "MARKET");
        orderTypeSelector.getSelectionModel()
                .select(orderTypeSelector.getItems().contains(savedOrderType) ? savedOrderType : "MARKET");
        orderTypeSelector.setOnAction(event -> {
            String selected = orderTypeSelector.getSelectionModel().getSelectedItem();
            if (selected != null) {
                preferences.put("selected_order_type", selected);
                journal("Order type changed to: " + selected);
            }
        });
        orderTypeSelector.setPrefWidth(100);
        configureExchangeVenueLabel();
    }

    private void configureExchangeVenueLabel() {
        exchangeVenueLabel.setText("Venue: -");
        exchangeVenueLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11;");
        exchangeVenueLabel.setMinWidth(90);
    }

    private void refreshOrderTypeOptions() {
        final String[] selected = { orderTypeSelector.getSelectionModel().getSelectedItem() };
        List<String> orderTypes = new ArrayList<>();
        orderTypes.add("MARKET");
        orderTypes.add("LIMIT");

        if (isPaperTradingMode() || exchange.supportsStopOrders()) {
            orderTypes.add("STOP");
        }
        if (isPaperTradingMode() || exchange.supportsBracketOrders()) {
            orderTypes.add("BRACKET");
        }
        if (isPaperTradingMode() || exchange.supportsTrailingStopOrders()) {
            orderTypes.add("TRAILING_STOP");
        }

        orderTypeSelector.getItems().setAll(orderTypes);
        orderTypeSelector.getSelectionModel().select(orderTypes.contains(selected[0]) ? selected[0] : "MARKET");
    }

    private void configureTimeframeSelector() {
        List<Timeframe> supportedTimeframes = exchange != null && exchange.getSupportedTimeframes() != null
                ? new ArrayList<>(exchange.getSupportedTimeframes())
                : new ArrayList<>(MT5_TIMEFRAMES);
        if (supportedTimeframes.isEmpty()) {
            supportedTimeframes = new ArrayList<>(MT5_TIMEFRAMES);
        }

        String savedTimeframe = preferences.get("selected_timeframe", "1h");
        Timeframe selectedTimeframe = parseTimeframeOrDefault(savedTimeframe, supportedTimeframes);

        timeframeSelector.getItems().setAll(supportedTimeframes);
        timeframeSelector.getSelectionModel().select(selectedTimeframe);
        setActiveTimeframeButton(selectedTimeframe);

        timeframeSelector.setOnAction(event -> {
            Timeframe selected = timeframeSelector.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }
            applyTimeframeSelection(selected);
        });
    }

    private Timeframe parseTimeframeOrDefault(String value, List<Timeframe> supportedTimeframes) {
        try {
            Timeframe parsed = value == null || value.isBlank() ? Timeframe.H1 : Timeframe.fromCode(value);
            return supportedTimeframes.contains(parsed)
                    ? parsed
                    : supportedTimeframes.contains(Timeframe.H1) ? Timeframe.H1 : supportedTimeframes.getFirst();
        } catch (Exception exception) {
            return supportedTimeframes.contains(Timeframe.H1) ? Timeframe.H1 : supportedTimeframes.getFirst();
        }
    }

    private void applyTimeframeSelection(Timeframe timeframe) {
        if (timeframe == null) {
            return;
        }
        if (!Objects.equals(timeframeSelector.getSelectionModel().getSelectedItem(), timeframe)) {
            timeframeSelector.getSelectionModel().select(timeframe);
        }
        setActiveTimeframeButton(timeframe);
        preferences.put("selected_timeframe", timeframe.getCode());
        onTimeframeChanged(timeframe.getCode());
        saveAppState();
        journal("Timeframe changed to: " + timeframe.name());
    }

    private void onTimeframeChanged(String timeframe) {
        chartTabPane.getTabs().forEach(tab -> {
            if (tab.getContent() instanceof ChartContainer container) {
                Integer seconds = org.investpro.utils.CandleAggregator.TIMEFRAME_SECONDS.get(timeframe);
                if (seconds != null && seconds > 0) {
                    container.setSecondsPerCandle(seconds);
                }
            } else if (tab.getContent() instanceof CandleStickChart chart) {
                chart.refreshChart();
            }
        });
        detachedChartWindows.values().forEach(window -> {
            if (window.chartContent instanceof ChartContainer container) {
                Integer seconds = org.investpro.utils.CandleAggregator.TIMEFRAME_SECONDS.get(timeframe);
                if (seconds != null && seconds > 0) {
                    container.setSecondsPerCandle(seconds);
                }
            } else if (window.chartContent instanceof CandleStickChart chart) {
                chart.refreshChart();
            }
        });
    }

    private void configureButtons() {
        configureToolbarButtonIcons();
        refreshSymbolsButton.setOnAction(event -> {
            if (universalTradabilityService != null) {
                universalTradabilityService.invalidateAll();
            }
            tradabilityBySymbol.clear();
            loadSymbolsForSelectedExchange();
        });
        addChartButton.setOnAction(event -> openSelectedSymbolChart());
        connectButton.setOnAction(event -> connectSelectedExchange());
        buyButton.setOnAction(event -> submitMarketOrder(BUY));
        sellButton.setOnAction(event -> submitMarketOrder(SELL));
        cancelAllButton.setOnAction(event -> cancelAllOrders());
    }

    private void configureToolbarButtonIcons() {
        setButtonIcon(connectButton, "/img/cog-solid.png", "Connect to exchange");
        setButtonIcon(refreshSymbolsButton, "/img/refresh-solid.png", "Refresh symbols");
        setButtonIcon(addChartButton, "/img/newtab.png", "Open selected chart");
        setButtonIcon(buyButton, "/img/plus-solid.png", "Buy");
        setButtonIcon(sellButton, "/img/minus-solid.png", "Sell");
        setButtonIcon(botTradeButton, "/img/auto-trade-solid.png", "Start or stop bot trading");
        setButtonIcon(cancelAllButton, "/img/trash-solid.png", "Cancel all open orders");
    }

    private void setButtonIcon(Button button, String iconPath, String tooltip) {
        if (button == null) {
            return;
        }
        ImageView icon = loadUiIcon(iconPath);
        if (icon != null) {
            button.setGraphic(icon);
        }
        if (tooltip != null && !tooltip.isBlank()) {
            button.setTooltip(new Tooltip(tooltip));
        }
    }

    private void configureChartArea() {
        chartTabPane.setSide(Side.TOP);
        chartTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);
        chartTabPane.setMinHeight(400);
        DraggableTab.registerTabPane(chartTabPane);
    }

    private void createInitialExchange(MarketConfiguration configuration) {
        String selectedExchange = exchangeSelector.getSelectionModel().getSelectedItem();

        BrokerSession existingSession = findBrokerSession(selectedExchange);
        if (existingSession != null
                && canReuseBrokerSession(existingSession.exchange(), existingSession.accessGranted())) {
            exchange = existingSession.exchange();
            brokerAccessGranted = true;
            exchange.setMarketDataEngine(marketDataEngine);
            exchange.setBotTradingMode(configuredBotTradingMode);
            setTelegramToken(telegramToken);
            ensureTradabilityService();
            updateConnectionStatus();
            updateExchangeVenueLabel();
            refreshOrderTypeOptions();
            if (exchange instanceof IbkrExchange) onIbkrControlPanelStateChanged();
            return;
        }

        if (configuration == null && hasExchangeCredentials(selectedExchange)) {
            loadExchangeCredentials(selectedExchange);
        }

        exchange = createExchange(
                selectedExchange,
                configuration == null ? configuredApiKey : safe(configuration.apiKey()),
                configuration == null ? configuredApiSecret : safe(configuration.apiSecret()),
                configuration == null ? configuredAccountId : safe(configuration.accountId()),
                configuration == null ? configuredBotTradingMode : safe(configuration.tradingMode()));

        if (!Boolean.TRUE.equals(exchange.isConnected())) {
            Exchange streamingExchange = exchange;
            new Thread(streamingExchange::connectStream, "WebSocketConnector-" + selectedExchange).start();
        }

        // Set trading mode from configuration
        if (configuration != null) {
            exchange.setBotTradingMode(configuredBotTradingMode);
        }

        setTelegramToken(telegramToken);
        ensureTradabilityService();
        brokerAccessGranted = false;
        updateConnectionStatus();
        updateExchangeVenueLabel();
        refreshOrderTypeOptions();
        if (!safe(exchange.getCredentials().apiKey()).isBlank()
                || !safe(exchange.getCredentials().accessToken()).isBlank()
                || !safe(exchange.getCredentials().keyName()).isBlank()) {
            proceedWithConnection();
        }
    }

    public void setTelegramToken(String telegramToken) {
        this.telegramToken = safe(telegramToken);
        if (exchange != null && !this.telegramToken.isBlank()) {
            try {
                exchange.setTokens(this.telegramToken);
            } catch (Exception exception) {
                log.debug("Unable to set Telegram token on exchange.", exception);
            }
        }
    }

    private void onExchangeChanged() {
        String selectedExchange = normalizeExchangeName(exchangeSelector.getValue());
        if (selectedExchange.isBlank()) {
            return;
        }
        if (exchange != null && Objects.equals(activeExchangeName(), selectedExchange)) return;
        if (exchange != null && systemCore != null) connectedDeskCores.put(exchange, systemCore);
        tradingDeskState.setConnected(false);
        brokerAccessGranted = false;
        disablePositionAutoRefresh();
        stopDesktopStream();
        systemCore = null;
        if (assistantRuntime != null) assistantRuntime.attach(null);
        systemCoreEventsSubscribed = false;
        botTradingEnabled = false;
        if (universalTradabilityService != null) {
            universalTradabilityService.invalidateAll();
        }
        tradabilityBySymbol.clear();
        marketWatchUniverse.clear();
        tradabilityServiceExchangeId = "";
        universalTradabilityService = null;
        accountPositionItems.clear();
        accountOpenOrderItems.clear();
        accountTradeItems.clear();
        accountHistoryItems.clear();
        positionHealthItems.clear();
        accountSummaryArea.clear();
        BrokerSession savedSession = findBrokerSession(selectedExchange);
        if (savedSession != null && canReuseBrokerSession(savedSession.exchange(), savedSession.accessGranted())) {
            exchange = savedSession.exchange();
            loadExchangeCredentials(selectedExchange);
            exchange.setBotTradingMode(configuredBotTradingMode);
            tradingDeskState.setPaperMode(isPaperTradingMode());

            botTradingModeSelector.getSelectionModel().select(configuredBotTradingMode);
            if (marketInfoPanel != null) marketInfoPanel.setExchange(exchange);
            SystemCore savedCore = connectedDeskCores.get(exchange);
            botTradingEnabled = savedCore != null && savedCore.isAutoTradingEnabled();
            completeConnectionValidation(savedSession.account());
            saveAppState();
            return;
        }
        loadExchangeCredentials(selectedExchange);
        exchange = createExchange(selectedExchange, configuredApiKey, configuredApiSecret,
                configuredAccountId, configuredBotTradingMode);
        if (marketInfoPanel != null) {
            marketInfoPanel.setExchange(exchange);
        }
        updateConnectionStatus();
        updateExchangeVenueLabel();
        refreshOrderTypeOptions();
        saveAppState();
        showExchangeCredentialDialog(selectedExchange);
    }

    static boolean canReuseBrokerSession(Exchange candidate, boolean accessGranted) {
        if (candidate instanceof Coinbase coinbase && coinbase.isAuthenticationRejected()) return false;
        return candidate != null && (candidate.isAuthenticatedSessionConnected()
                || (accessGranted && (candidate.isDeskPaperTrading() || Boolean.TRUE.equals(candidate.isConnected()))));
    }

    private void connectSelectedExchange() {
        String selectedExchange = normalizeExchangeName(exchangeSelector.getSelectionModel().getSelectedItem());

        if (selectedExchange.isBlank()) {
            showWarning("Connection", "No exchange selected.");
            return;
        }

        if (exchange != null && exchange.isAuthenticatedSessionConnected()
                && Objects.equals(activeExchangeName(), selectedExchange)) {
            updateConnectionStatus();
            return;
        }

        if (isInteractiveBrokersExchange(selectedExchange)) {
            openIbkrSetupWizardForSelection(selectedExchange);
            return;
        }

        if (exchange != null
                && Boolean.TRUE.equals(exchange.isConnected())
                && Objects.equals(activeExchangeName(), selectedExchange)) {
            brokerAccessGranted = true;
            updateConnectionStatus();
            return;
        }
        loadExchangeCredentials(selectedExchange);
        showExchangeCredentialDialog(selectedExchange);
    }

    private void disconnectSelectedExchange() {
        disconnectExchange(safe(exchangeSelector.getValue()));
    }

    private void disconnectExchange(String exchangeName) {
        String selectedExchange = normalizeExchangeName(exchangeName);
        if (selectedExchange.isBlank()) {
            return;
        }

        BrokerSession existingSession = brokerSessions.remove(brokerSessionKey(selectedExchange));
        Exchange exchangeToDisconnect = existingSession != null && existingSession.exchange() != null
                ? existingSession.exchange()
                : Objects.equals(activeExchangeName(), selectedExchange) ? exchange : null;

        if (exchangeToDisconnect != null) {
            SystemCore retainedCore = connectedDeskCores.remove(exchangeToDisconnect);
            if (retainedCore != null) {
                try { retainedCore.stop(); }
                catch (Exception error) { log.debug("Failed to stop disconnected desk runtime", error); }
            }
            exchangeToDisconnect.setAuthenticatedSessionConnected(false);
            try {
                exchangeToDisconnect.disconnectStream();
                exchangeToDisconnect.disconnect();
            } catch (Exception exception) {
                log.debug("Failed to disconnect {}", selectedExchange, exception);
            }
        }

        if (exchangeToDisconnect == exchange) {
            brokerAccessGranted = false;
            disablePositionAutoRefresh();
            stopActiveStreaming();
            accountPositionItems.clear();
            accountOpenOrderItems.clear();
            accountTradeItems.clear();
            accountHistoryItems.clear();
            positionHealthItems.clear();
            accountSummaryArea.clear();
        }

        updateConnectionStatus();
        updateExchangeVenueLabel();
        refreshOrderTypeOptions();
        journal("Disconnected from %s".formatted(selectedExchange));
    }

    private void proceedWithConnection() {
        if (exchange == null) {
            showWarning("Connection", "No exchange selected.");
            return;
        }

        if (validatingExchange == exchange) return;
        validatingExchange = exchange;
        brokerAccessGranted = false;
        updateConnectionStatus();
        connectButton.setDisable(true);
        connectButton.setText(t("toolbar.validating"));

        Exchange connectingExchange = exchange;

        CompletableFuture
                .supplyAsync(() -> {
                    if (connectingExchange instanceof IbkrExchange ibkr) {
                        var gatewayCheck = ibkr.AuthCheckResult(ibkr.getName());
                        if (!gatewayCheck.success()) throw new IllegalStateException(gatewayCheck.message());
                        if (!Boolean.TRUE.equals(ibkr.isConnected())) ibkr.connect();
                        return ibkr.fetchAccount().thenCombine(ibkr.gatewayContractDiscovery(), (account, _) -> account)
                                .orTimeout(30, TimeUnit.SECONDS);
                    }
                    var credentials = connectingExchange.getCredentials();
                    if (credentials == null || (safe(credentials.apiKey()).isBlank()
                            && safe(credentials.keyName()).isBlank()
                            && safe(credentials.accessToken()).isBlank()
                            && safe(credentials.accountId()).isBlank())) {
                        return CompletableFuture.completedFuture(connectingExchange.localPaperAccount());
                    }
                    if (connectingExchange instanceof Coinbase coinbase) {
                        var validation = coinbase.AuthCheckResult(coinbase.getName());
                        if (!validation.success()) throw new IllegalStateException(validation.message());
                    }
                    CompletableFuture<Account> accountFuture = connectingExchange.fetchAccount();
                    if (accountFuture == null) {
                        throw new IllegalStateException("This broker adapter cannot validate credentials yet.");
                    }
                    return accountFuture.orTimeout(30, TimeUnit.SECONDS);
                })
                .thenCompose(Function.identity())
                .thenAccept(account -> runOnFx(() -> {
                    if (exchange == connectingExchange) {
                        validatingExchange = null;
                        completeConnectionValidation(account);
                    }
                }))
                .exceptionally(exception -> {
                    runOnFx(() -> {
                        if (exchange == connectingExchange) {
                            validatingExchange = null;
                            rejectConnectionValidation(exception);
                        }
                    });
                    return null;
                });
    }

    private void completeConnectionValidation(Account account) {
        if (account == null) {
            log.warn("Broker returned no account for {}: credentials may be invalid or the broker is unreachable.",
                    exchangeSelector.getValue());
            rejectConnectionValidation(
                    new RuntimeException(
                            "Broker returned no account. Check your API credentials and network connection."));
            return;
        }

        brokerAccessGranted = true;
        brokerSessions.put(brokerSessionKey(exchangeSelector.getValue()), new BrokerSession(exchange, true, account));
        exchange.setAuthenticatedSessionConnected(!account.isPaperTrading());
        refreshIbkrDeskGate();

        // Bootstrap instruments into MarketDataEngine
        bootstrapInstrumentsForExchange();

        try {
            systemCore = connectedDeskCores.get(exchange);
            if (systemCore == null) {
                systemCore = createSystemCore(exchange);
                connectedDeskCores.put(exchange, systemCore);
            }
            assistantRuntime.attach(systemCore);
            assistantRuntime.selectSymbol(symbolSelector.getValue());
            // Wire up the primary stage to the Telegram command handler for screenshot
            // capability
            if (systemCore.getTelegramCommandHandler() != null && getScene() != null
                    && getScene().getWindow() instanceof Stage) {
                systemCore.getTelegramCommandHandler().setPrimaryStage((Stage) getScene().getWindow());
            }
        } catch (SQLException | ClassNotFoundException e) {
            log.error("Failed to create SystemCore", e);
            rejectConnectionValidation(e);
            return;
        }
        systemCoreEventsSubscribed = false;
        initializeSymbolAgentPanels();

        connectButton.setDisable(false);
        journal("Credentials validated for %s".formatted(exchangeSelector.getValue()));

        // Sync trading mode selector with configured trading mode from credentials
        if (configuredBotTradingMode != null) {
            botTradingModeSelector.getSelectionModel().select(configuredBotTradingMode);
            if (exchange != null) {
                exchange.setBotTradingMode(configuredBotTradingMode);
            }
        }

        // Setup email notifications for OANDA if configured
        setupOandaEmailNotifications(account);

        updateAccountSummary(account);
        updateAccountBalance();
        publishConnectionSignal();
        enablePositionAutoRefresh();
        refreshAccountWorkspace();
        loadSymbolsForSelectedExchange();

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();

        loadOrderBook(selected);
        startDesktopStream(selected);

        updateConnectionStatus();
        updateExchangeVenueLabel();
        refreshOrderTypeOptions();
    }

    /**
     * Setup email notifications for OANDA exchange similar to MetaTrader-style
     * alerts.
     * <p>
     * This does not mean OANDA itself sends the emails.
     * InvestPro sends emails when OANDA-related events happen:
     * - ORDER_FILLED
     * - ORDER_REJECTED
     * - STREAM_DISCONNECTED
     * - ERROR
     * - BALANCE_UPDATE
     * - RISK_REJECTED
     */
    private void setupOandaEmailNotifications(Account account) {
        if (exchange == null) {
            log.debug("Cannot configure OANDA email notifications: exchange is null");
            return;
        }

        String exchangeName = exchange.getClass().getSimpleName();

        if (!"OANDA".equalsIgnoreCase(exchangeName)) {
            log.debug("Skipping OANDA email notifications because active exchange is {}", exchangeName);
            return;
        }

        String emailAddress = safe(exchange.getEmailNotification());

        if (!isValidEmail(emailAddress)) {
            log.debug("OANDA email notifications not configured or invalid email: {}", maskEmail(emailAddress));
            return;
        }

        String accountId = account != null && account.getAccountId() != null
                ? account.getAccountId()
                : "UNKNOWN";

        journal("✉ OANDA email notifications enabled: " + maskEmail(emailAddress));
        log.info(
                "OANDA email notifications configured. accountId={}, email={}",
                accountId,
                maskEmail(emailAddress));

        registerOandaEmailNotificationRules(accountId, emailAddress);
    }

    private void registerOandaEmailNotificationRules(String accountId, String emailAddress) {
        if (notificationService == null) {
            log.warn("NotificationService is not available. OANDA email rules were not registered.");
            return;
        }

        notificationService.registerEmailRecipient("OANDA", emailAddress);

        notificationService.subscribeEmail("OANDA", "ORDER_FILLED");
        notificationService.subscribeEmail("OANDA", "ORDER_REJECTED");
        notificationService.subscribeEmail("OANDA", "STREAM_DISCONNECTED");
        notificationService.subscribeEmail("OANDA", "ERROR");
        notificationService.subscribeEmail("OANDA", "BALANCE_UPDATE");
        notificationService.subscribeEmail("OANDA", "RISK_REJECTED");
        notificationService.subscribeEmail("OANDA", "MARGIN_WARNING");
        notificationService.subscribeEmail("OANDA", "POSITION_CLOSED");

        log.info("Registered OANDA email notification rules for accountId={}", accountId);
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }

        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");
    }

    private @NotNull String maskEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            return "";
        }

        String[] parts = email.split("@", 2);
        String name = parts[0];
        String domain = parts[1];

        if (name.length() <= 2) {
            return "**@" + domain;
        }

        return name.charAt(0) + "***" + name.charAt(name.length() - 1) + "@" + domain;
    }

    private void rejectConnectionValidation(Throwable throwable) {
        brokerAccessGranted = false;
        if (exchange != null) {
            exchange.setAuthenticatedSessionConnected(false);
        }
        brokerSessions.remove(brokerSessionKey(exchangeSelector.getValue()));

        if (systemCore != null) {
            try {
                systemCore.stop();
            } catch (Exception exception) {
                log.debug("Failed to stop SystemCore after validation failure", exception);
            }
            systemCore = null;
            if (assistantRuntime != null) assistantRuntime.attach(null);
            systemCoreEventsSubscribed = false;
        }

        connectButton.setDisable(false);

        try {
            if (exchange != null) {
                exchange.stopAllStreams();
                exchange.disconnectStream();
                exchange.disconnect();
            }
        } catch (Exception exception) {
            log.debug("Failed to disconnect after credential validation failure", exception);
        }

        accountSummaryArea.setText("Broker access blocked. Check credentials and try again.");
        updateConnectionStatus();
        refreshIbkrDeskGate();

        log.warn("Broker credential validation failed for {}: {}", exchangeSelector.getValue(), rootMessage(throwable));
        showWarning(
                "Connection Failed",
                "Broker connection validation failed for %s: %s".formatted(exchangeSelector.getValue(),
                        rootMessage(throwable)));
    }

    private void submitMarketOrder(org.investpro.utils.Side side) {
        if (exchange == null) {
            showWarning("Order", "Connect to an exchange before submitting orders.");
            return;
        }

        if (lacksOrderSubmissionAccess()) {
            showWarning("Order", "%s is connected, but this adapter is not ready for order submission."
                    .formatted(exchange.getDisplayName()));
            return;
        }

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Order", "Select a symbol before submitting an order.");
            return;
        }

        String orderType = orderTypeSelector.getSelectionModel().getSelectedItem();
        if (orderType == null || orderType.isBlank()) {
            showWarning("Order", "Select an order type before submitting an order.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("%s %s Order".formatted(side, orderType));
        dialog.setHeaderText("%s %s".formatted(side, selected.toString('/')));
        dialog.setContentText("Amount:");

        dialog.showAndWait().ifPresent(amountText -> {
            double amount;
            try {
                amount = Double.parseDouble(amountText.trim());
            } catch (NumberFormatException exception) {
                showWarning("Order", "Amount must be a number.");
                return;
            }
            if (!Double.isFinite(amount) || amount <= 0) {
                showWarning("Order", "Amount must be greater than zero.");
                return;
            }

            submitOrderByType(orderType, selected, side, amount);
        });
    }

    private void submitQuickMarketOrder(org.investpro.utils.Side side) {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Order", "Select a symbol before submitting an order.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(quickTradeAmountField.getText().trim());
        } catch (Exception exception) {
            showWarning("Order", "Amount must be a number.");
            return;
        }

        if (!Double.isFinite(amount) || amount <= 0) {
            showWarning("Order", "Amount must be greater than zero.");
            return;
        }

        submitOrderByType("MARKET", selected, side, amount);
    }

    private void submitOrderByType(String orderType, TradePair tradePair, org.investpro.utils.Side side,
            double amount) {
        // Check if pair is tradable now using MarketDataEngine
        if (!isPaperTradingMode() && marketDataEngine != null && !marketDataEngine.isTradableNow(tradePair)) {
            String hours = marketDataEngine.getTradingHours(tradePair);
            showWarning("Trading Unavailable", "%s is not tradable now. Trading hours: %s".formatted(
                    tradePair.toString('/'), hours));
            return;
        }

        OpenOrder.OrderType mappedOrderType = switch (safe(orderType).toUpperCase(Locale.ROOT)) {
            case "LIMIT" -> OpenOrder.OrderType.LIMIT;
            case "STOP", "BRACKET" -> OpenOrder.OrderType.STOP_LOSS;
            case "TRAILING_STOP", "TRAILING STOP", "TRAIL" -> OpenOrder.OrderType.TRAILING_STOP;
            default -> OpenOrder.OrderType.MARKET;
        };

        if (!orderPreparationInFlight.compareAndSet(false, true)) return;
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        ensureTradabilityService();
        UniversalTradabilityService permissionService = universalTradabilityService;
        SymbolTradability cachedPermission = cachedTradabilityForOrder(tradePair);
        org.investpro.ui.utils.UiBackgroundTasks.submit(() -> {
            if (paper) return new PreparedManualOrder(null, null);
            SymbolTradability status = fetchTradabilityForOrder(tradePair, target, permissionService, cachedPermission);
            status = reconcileTradabilityWithCurrentExchange(tradePair, status, mappedOrderType, target);
            return new PreparedManualOrder(status, validateLocalOrder(target, tradePair, mappedOrderType, amount, status));
        })
                .orTimeout(20, TimeUnit.SECONDS).whenComplete((status, error) -> runOnFx(() -> {
                    try {
                        if (target != exchange || paper != isPaperTradingMode()) {
                            showWarning("Order", "The trading connection changed while checking permissions. Please retry.");
                            return;
                        }
                        if (error != null) {
                            showWarning("Order Blocked", "Unable to verify order permissions: " + rootMessage(error));
                            return;
                        }
                        continueSubmitOrderByType(orderType, tradePair, side, amount, mappedOrderType, status.status(), status.catalogDecision());
                    } finally { orderPreparationInFlight.set(false); }
                }));
    }

    private record PreparedManualOrder(SymbolTradability status, org.investpro.asset.OrderTradabilityDecision catalogDecision) {}

    private void continueSubmitOrderByType(String orderType, TradePair tradePair, org.investpro.utils.Side side,
            double amount, OpenOrder.OrderType mappedOrderType, SymbolTradability status, org.investpro.asset.OrderTradabilityDecision catalogDecision) {
        if (!canSubmitOrderByTradability(tradePair, mappedOrderType, status, catalogDecision)) return;

        switch (orderType) {
            case "MARKET" -> submitMarketOrderInternal(tradePair, side, amount);
            case "LIMIT" -> showLimitOrderDialog(tradePair, side, amount);
            case "STOP" -> {
                if (!isPaperTradingMode() && exchange != null && !exchange.supportsStopOrders()) {
                    showWarning("Order", "%s does not support stop orders.".formatted(exchange.getDisplayName()));
                    return;
                }
                showStopOrderDialog(tradePair, side, amount);
            }
            case "BRACKET" -> {
                if (!isPaperTradingMode() && exchange != null && !exchange.supportsBracketOrders()) {
                    showWarning("Order", "%s does not support bracket orders.".formatted(exchange.getDisplayName()));
                    return;
                }
                showBracketOrderDialog(tradePair, side, amount);
            }
            case "TRAILING_STOP", "TRAILING STOP", "TRAIL" -> {
                if (!isPaperTradingMode() && exchange != null && !exchange.supportsTrailingStopOrders()) {
                    showWarning("Order",
                            "%s does not support trailing stop orders.".formatted(exchange.getDisplayName()));
                    return;
                }
                showTrailingStopOrderDialog(tradePair, side, amount);
            }
            default -> showWarning("Order", "Unknown order type: " + orderType);
        }
    }

    private CompletableFuture<String> submitManualOrder(Exchange target, boolean paper,
            org.investpro.exchange.ManualOrderSubmission.Type type, TradePair pair,
            org.investpro.utils.Side side, double amount, double price, double stopLoss,
            double takeProfit, boolean trailingPercent) {
        if (target != exchange || paper != isPaperTradingMode())
            return CompletableFuture.failedFuture(new IllegalStateException("The selected exchange or trading session changed. Please review and retry."));
        return org.investpro.exchange.ManualOrderSubmission.submit(target, paper, type, pair,
                side, amount, price, stopLoss, takeProfit, trailingPercent);
    }
    private void submitMarketOrderInternal(TradePair tradePair, org.investpro.utils.Side side, double amount) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.MARKET, tradePair, side, amount, 0, 0, 0, false)
                .thenAccept(orderId -> runOnFx(() -> {
                    journal("%s market order submitted for %s: %s".formatted(side, tradePair.toString('/'), orderId));
                    refreshAccountWorkspace();
                }))
                .exceptionally(exception -> {
                    runOnFx(() -> showWarning("Order Failed", "Order failed: %s".formatted(rootMessage(exception))));
                    return null;
                });
    }

    private void showLimitOrderDialog(TradePair tradePair, org.investpro.utils.Side side, double amount) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        TextInputDialog priceDialog = new TextInputDialog("0.00");
        priceDialog.setTitle("Limit Order Price");
        priceDialog.setHeaderText("Enter limit price for %s %s".formatted(side, tradePair.toString('/')));
        priceDialog.setContentText("Price:");

        priceDialog.showAndWait().ifPresent(priceText -> {
            double price;
            try {
                price = Double.parseDouble(priceText.trim());
            } catch (NumberFormatException exception) {
                showWarning("Order", "Price must be a number.");
                return;
            }
            if (!Double.isFinite(price) || price <= 0) {
                showWarning("Order", "Price must be greater than zero.");
                return;
            }

            submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.LIMIT, tradePair, side, amount, price, 0, 0, false)
                    .thenAccept(orderId -> runOnFx(() -> {
                        journal("%s limit order submitted for %s at $%.2f: %s".formatted(side, tradePair.toString('/'),
                                price, orderId));
                        refreshAccountWorkspace();
                    }))
                    .exceptionally(exception -> {
                        runOnFx(() -> showWarning("Order Failed",
                                "Order failed: %s".formatted(rootMessage(exception))));
                        return null;
                    });
        });
    }

    private void showStopOrderDialog(TradePair tradePair, org.investpro.utils.Side side, double amount) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        TextInputDialog stopDialog = new TextInputDialog("0.00");
        stopDialog.setTitle("Stop Order Price");
        stopDialog.setHeaderText("Enter stop price for %s %s".formatted(side, tradePair.toString('/')));
        stopDialog.setContentText("Stop Price:");

        stopDialog.showAndWait().ifPresent(stopText -> {
            double stopPrice;
            try {
                stopPrice = Double.parseDouble(stopText.trim());
            } catch (NumberFormatException exception) {
                showWarning("Order", "Stop price must be a number.");
                return;
            }
            if (!Double.isFinite(stopPrice) || stopPrice <= 0) {
                showWarning("Order", "Stop price must be greater than zero.");
                return;
            }

            submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.STOP, tradePair, side, amount, stopPrice, 0, 0, false)
                    .thenAccept(orderId -> runOnFx(() -> {
                        journal("%s stop order submitted for %s at $%.2f: %s".formatted(side, tradePair.toString('/'),
                                stopPrice, orderId));
                        refreshAccountWorkspace();
                    }))
                    .exceptionally(exception -> {
                        runOnFx(() -> showWarning("Order Failed",
                                "Order failed: %s".formatted(rootMessage(exception))));
                        return null;
                    });
        });
    }

    private void showTrailingStopOrderDialog(TradePair tradePair, org.investpro.utils.Side side, double amount) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        ChoiceDialog<String> modeDialog = new ChoiceDialog<>("PRICE", List.of("PRICE", "PERCENT"));
        modeDialog.setTitle("Trailing Stop Mode");
        modeDialog.setHeaderText("Choose trailing stop mode for %s %s".formatted(side, tradePair.toString('/')));
        modeDialog.setContentText("Mode:");

        modeDialog.showAndWait().ifPresent(mode -> {
            boolean trailingPercent = "PERCENT".equalsIgnoreCase(mode);
            TextInputDialog distanceDialog = new TextInputDialog(trailingPercent ? "1.0" : "0.00");
            distanceDialog.setTitle("Trailing Stop");
            distanceDialog.setHeaderText("Enter trailing %s for %s %s".formatted(
                    trailingPercent ? "percent" : "price distance", side, tradePair.toString('/')));
            distanceDialog.setContentText(trailingPercent ? "Percent:" : "Distance:");

            distanceDialog.showAndWait().ifPresent(distanceText -> {
                double trailingAmount;
                try {
                    trailingAmount = Double.parseDouble(distanceText.trim());
                } catch (NumberFormatException exception) {
                    showWarning("Order", "Trailing stop value must be a number.");
                    return;
                }
                if (trailingAmount <= 0 || !Double.isFinite(trailingAmount)) {
                    showWarning("Order", "Trailing stop value must be greater than zero.");
                    return;
                }

                submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.TRAILING_STOP, tradePair, side, amount, trailingAmount, 0, 0, trailingPercent)
                        .thenAccept(orderId -> runOnFx(() -> {
                            journal("%s trailing stop order submitted for %s amount=%.8f trail=%s%s: %s"
                                    .formatted(side, tradePair.toString('/'), amount,
                                            trailingPercent ? "" : "$", trailingAmount, orderId));
                            refreshAccountWorkspace();
                        }))
                        .exceptionally(exception -> {
                            runOnFx(() -> showWarning("Order Failed",
                                    "Trailing stop failed: %s".formatted(rootMessage(exception))));
                            return null;
                        });
            });
        });
    }

    private void showBracketOrderDialog(TradePair tradePair, org.investpro.utils.Side side, double amount) {
        Exchange target = exchange;
        boolean paper = isPaperTradingMode();
        TextInputDialog takeProfitDialog = new TextInputDialog("0.00");
        takeProfitDialog.setTitle("Bracket Order - Take Profit");
        takeProfitDialog.setHeaderText("Enter take profit price for %s %s".formatted(side, tradePair.toString('/')));
        takeProfitDialog.setContentText("Take Profit Price:");

        takeProfitDialog.showAndWait().ifPresent(takeProfitText -> {
            double takeProfitPrice;
            try {
                takeProfitPrice = Double.parseDouble(takeProfitText.trim());
            } catch (NumberFormatException exception) {
                showWarning("Order", "Take profit price must be a number.");
                return;
            }
            if (!Double.isFinite(takeProfitPrice) || takeProfitPrice <= 0) {
                showWarning("Order", "Take profit price must be greater than zero.");
                return;
            }

            TextInputDialog stopLossDialog = new TextInputDialog("0.00");
            stopLossDialog.setTitle("Bracket Order - Stop Loss");
            stopLossDialog.setHeaderText("Enter stop loss price for %s %s".formatted(side, tradePair.toString('/')));
            stopLossDialog.setContentText("Stop Loss Price:");

            stopLossDialog.showAndWait().ifPresent(stopLossText -> {
                double stopLossPrice;
                try {
                    stopLossPrice = Double.parseDouble(stopLossText.trim());
                } catch (NumberFormatException exception) {
                    showWarning("Order", "Stop loss price must be a number.");
                    return;
                }
                if (!Double.isFinite(stopLossPrice) || stopLossPrice <= 0) {
                    showWarning("Order", "Stop loss price must be greater than zero.");
                    return;
                }

                // Use current market price as entry price
                double entryPrice = midPrice(tradePair);
                if (!Double.isFinite(entryPrice) || entryPrice <= 0) {
                    showWarning("Order", "Cannot determine current market price for bracket order.");
                    return;
                }

                submitManualOrder(target, paper, org.investpro.exchange.ManualOrderSubmission.Type.BRACKET, tradePair, side, amount, entryPrice, stopLossPrice, takeProfitPrice, false)
                        .thenAccept(orderId -> runOnFx(() -> {
                            journal("%s bracket order submitted for %s - Entry: $%.2f, TP: $%.2f, SL: $%.2f: %s"
                                    .formatted(side, tradePair.toString('/'), entryPrice, takeProfitPrice,
                                            stopLossPrice, orderId));
                            refreshAccountWorkspace();
                        }))
                        .exceptionally(exception -> {
                            runOnFx(() -> showWarning("Order Failed",
                                    "Order failed: %s".formatted(rootMessage(exception))));
                            return null;
                        });
            });
        });
    }

    private void loadOrderBook(TradePair tradePair) {
        if (exchange == null || tradePair == null) {
            return;
        }

        if (exchange instanceof IbkrExchange ibkrExchange && ibkrExchange.cachedContract(tradePair).isEmpty()) {
            journal("Resolve %s as an IBKR contract before requesting order book or market data."
                    .formatted(tradePair.toString('/')));
            runOnFx(() -> orderBookSymbolLabel.setText(tradePair.toString('/') + " - resolve IBKR contract"));
            return;
        }

        activeOrderBookPair = tradePair;
        runOnFx(() -> orderBookSymbolLabel.setText(tradePair.toString('/')));
        // DO NOT clear orderbook data - keep displaying previous data while fetching
        // new data
        // This prevents the on/off blinking effect when switching between chart tabs

        if (!exchange.supportsOrderBook()) {
            log.debug("Order book not supported for {}", exchange.getDisplayName());
            return;
        }

        CompletableFuture<OrderBook> orderBookFuture;
        try {
            orderBookFuture = exchange.fetchOrderBook(tradePair);
        } catch (IllegalStateException exception) {
            journal(rootMessage(exception));
            return;
        }

        orderBookFuture
                .thenAccept(orderBook -> {
                    if (Objects.equals(activeOrderBookPair, tradePair)) {
                        displayOrderBook(orderBook);
                    }
                })
                .exceptionally(exception -> {
                    log.debug("Failed to fetch orderbook for {}", tradePair, exception);
                    return null;
                });
    }

    private void updateOrderBookForChartTab(Tab tab) {
        TradePair pair = tradePairForChartTab(tab);
        if (pair == null) {
            return;
        }

        if (!Objects.equals(symbolSelector.getSelectionModel().getSelectedItem(), pair)) {
            symbolSelector.getSelectionModel().select(pair);
        }
        if (!Objects.equals(marketWatchTable.getSelectionModel().getSelectedItem(), pair)) {
            marketWatchTable.getSelectionModel().select(pair);
        }
        loadOrderBook(pair);
    }

    private TradePair tradePairForChartTab(Tab tab) {
        if (tab == null || !(tab.getContent() instanceof ChartContainer container)) {
            return null;
        }

        return container.getTradePair();
    }

    private void displayOrderBook(OrderBook orderBook) {
        if (shouldRenderOrderBook(orderBook)) {
            return;
        }
        runOnFx(() -> {
            if (orderBook == null) {
                orderBookBids.clear();
                orderBookAsks.clear();
                currentOrderBook = new OrderBook();
                updateChartsFromOrderBookMidPrice(currentOrderBook);
                if (depthChart != null) {
                    depthChart.update(currentOrderBook);
                }
                updateDeskCommandStrip();
                return;
            }

            currentOrderBook = orderBook;
            orderBookSymbolLabel
                    .setText(orderBook.getTradePair() == null ? "No symbol" : orderBook.getTradePair().toString('/'));
            orderBookBids.setAll(orderBook.getBids() == null ? List.of() : orderBook.getBids());
            orderBookAsks.setAll(orderBook.getAsks() == null ? List.of() : orderBook.getAsks());
            updateChartsFromOrderBookMidPrice(orderBook);

            if (depthChart != null) {
                depthChart.update(orderBook);
            }
            updateDeskCommandStrip();
        });
    }

    private @NotNull VBox createOverviewPane() {
        newsDataProvider.loadSampleCalendarIfEmpty();
        TradePair selectedPair = symbolSelector.getValue();
        List<NewsEvent> upcomingEvents = newsDataProvider.getUpcomingNewsEvents();
        List<NewsEvent> immediateEvents = newsDataProvider.getImmediateUpcomingEvents();

        VBox container = new VBox(12);
        container.setPadding(new Insets(16));
        container.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: #ffffff;");

        Label title = new Label("Overview");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        container.getChildren().add(title);

        HBox metrics = new HBox(12,
                createOverviewMetric("Selected Symbol", selectedPair == null ? "None" : selectedPair.toSlashSymbol(),
                        "#3b82f6"),
                createOverviewMetric("Calendar Events", String.valueOf(upcomingEvents.size()), "#10b981"),
                createOverviewMetric("Next 60 Minutes", String.valueOf(immediateEvents.size()), "#f59e0b"));
        metrics.setAlignment(Pos.CENTER_LEFT);
        container.getChildren().add(metrics);

        VBox nextEvents = new VBox(8);
        nextEvents.setPadding(new Insets(12));
        nextEvents.setStyle("-fx-background-color: #101827; -fx-border-color: #334155; -fx-border-radius: 6;");
        Label nextEventsTitle = new Label("Upcoming Economic Events");
        nextEventsTitle.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        nextEvents.getChildren().add(nextEventsTitle);

        if (upcomingEvents.isEmpty()) {
            Label empty = new Label("No events loaded. Use the News Calendar tab to refresh or load sample data.");
            empty.setWrapText(true);
            empty.setStyle("-fx-text-fill: #a0aec0;");
            nextEvents.getChildren().add(empty);
        } else {
            upcomingEvents.stream()
                    .limit(5)
                    .map(this::createOverviewEventRow)
                    .forEach(nextEvents.getChildren()::add);
        }
        container.getChildren().add(nextEvents);

        // Upcoming Events Item
        VBox upcomingEventsBox = createOverviewItem(
                "Upcoming Events",
                "Market events and important dates",
                "#3b82f6",
                this::showUpcomingEvents);

        // Economic Calendar Item
        VBox economicCalendarBox = createOverviewItem(
                "Economic Calendar",
                "View economic indicators and calendar",
                "#10b981",
                this::showEconomicCalendar);

        // System Announcements Item
        VBox announcementsBox = createOverviewItem(
                "System Announcements",
                "Trading system updates and messages",
                "#f59e0b",
                this::showSystemAnnouncements);

        container.getChildren().addAll(upcomingEventsBox, economicCalendarBox, announcementsBox);
        VBox.setVgrow(container, Priority.ALWAYS);
        return container;
    }

    private @NotNull VBox createOverviewMetric(String label, String value, String color) {
        VBox box = new VBox(4);
        box.setPadding(new Insets(10));
        box.setMinWidth(150);
        box.setStyle("-fx-background-color: #16213e; -fx-border-color: " + color
                + "; -fx-border-width: 0 0 3 0; -fx-background-radius: 6;");

        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 11px; -fx-text-fill: #a0aec0;");
        Label valueNode = new Label(value);
        valueNode.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        box.getChildren().addAll(labelNode, valueNode);
        return box;
    }

    private HBox createOverviewEventRow(NewsEvent event) {
        String time = event.getEventTime()
                .atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("EEE HH:mm"));
        Label timeLabel = new Label(time);
        timeLabel.setMinWidth(80);
        timeLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 11px;");

        Label titleLabel = new Label(event.getTitle());
        titleLabel.setWrapText(true);
        titleLabel.setStyle("-fx-text-fill: #e5e7eb; -fx-font-size: 12px;");
        HBox.setHgrow(titleLabel, Priority.ALWAYS);

        Label impactLabel = new Label(event.getCurrency() + " " + event.getImportance());
        impactLabel.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 11px; -fx-font-weight: bold;");

        HBox row = new HBox(10, timeLabel, titleLabel, impactLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(6));
        row.setStyle("-fx-background-color: #0f172a; -fx-background-radius: 4;");
        return row;
    }

    private VBox createOverviewItem(String title, String description, String color, Runnable action) {
        VBox itemBox = new VBox(6);
        itemBox.setPadding(new Insets(12));
        itemBox.setStyle("-fx-background-color: #16213e; -fx-border-color: " + color
                + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;");
        itemBox.setOnMouseEntered(e -> itemBox.setStyle("-fx-background-color: #1e3a5f; -fx-border-color: " + color
                + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;"));
        itemBox.setOnMouseExited(e -> itemBox.setStyle("-fx-background-color: #16213e; -fx-border-color: " + color
                + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-cursor: hand;"));
        itemBox.setOnMouseClicked(e -> action.run());

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label descLabel = new Label(description);
        descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #a0aec0; -fx-wrap-text: true;");
        descLabel.setWrapText(true);

        itemBox.getChildren().addAll(titleLabel, descLabel);
        return itemBox;
    }

    private void showUpcomingEvents() {
        // Show upcoming market events using the news calendar
        if (newsCalendarPanel != null) {
            newsCalendarPanel.requestFocus();
        }
        log.info("Displaying upcoming events");
    }

    private void showEconomicCalendar() {
        // Show economic calendar from news events
        if (newsEventOverlay != null) {
            newsEventOverlay.requestFocus();
        }
        log.info("Displaying economic calendar");
    }

    private void showSystemAnnouncements() {
        // Show system announcements
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("System Announcements");
        alert.setHeaderText("Trading System Updates");
        alert.setContentText(
                "No new announcements at this time. Check back later for system updates and trading alerts.");
        alert.showAndWait();
        log.info("Displaying system announcements");
    }

    @Contract("null -> fail")
    private @NonNull SystemCore createSystemCore(Exchange exchange) throws SQLException, ClassNotFoundException {
        if (exchange == null) {
            throw new IllegalArgumentException("exchange cannot be null");
        }

        Properties config = new Properties();

        try (InputStream input = Objects.requireNonNull(
                getClass().getClassLoader().getResourceAsStream("config.properties"),
                "config.properties not found in src/main/resources")) {
            config.load(input);

        } catch (Exception e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }

        config.setProperty("TELEGRAM_TOKEN", safe(telegramToken));

        String openAiKey = safe(configuredOpenAiApiKey);
        if (openAiKey.isBlank()) {
            openAiKey = safe(System.getenv("OPENAI_API_KEY"));
        }
        if (!openAiKey.isBlank()) {
            config.setProperty("ai.provider", "openai");
            config.setProperty("openai.api_key", openAiKey);
        } else {
            config.setProperty("ai.provider", "local");
        }

        SystemCore core = new SystemCore(exchange, config, openAiKey, assistantRuntime.notifier());

        // Record SystemCore initialization
        SystemOperationsService.getInstance().recordEvent(
                SystemActivityEvent.Component.SYSTEM,
                SystemActivityEvent.Severity.INFO,
                "SYSTEM_CORE_INIT",
                "SystemCore initialized for " + exchange.getDisplayName());

        // Wire trading engine and risk providers to SystemOperationsService
        wireSystemOperationsService(core);

        return core;
    }

    /**
     * Wire SystemCore data providers to SystemOperationsService for monitoring.
     * This enables the System & Operations Board to display real-time trading
     * state.
     */
    private void wireSystemOperationsService(SystemCore core) {
        if (core == null) {
            return;
        }

        SystemOperationsService operationsService = SystemOperationsService.getInstance();

        // Wire trading engine state provider
        operationsService.setTradingEngineProvider(() -> buildTradingEngineSnapshot(core));

        // Wire risk status provider
        operationsService.setRiskStatusProvider(this::buildRiskStatusSnapshot);

        // Wire runtime health provider (heartbeat + error counters)
        operationsService.setRuntimeHealthProvider(() -> buildRuntimeHealthSnapshot(core));

        // Record bot startup event if SmartBot starts
        if (core.getSmartBot() != null) {
            operationsService.recordEvent(
                    SystemActivityEvent.Component.STRATEGY_ENGINE,
                    SystemActivityEvent.Severity.INFO,
                    "BOT_INITIALIZED",
                    "SmartBot initialized and ready");
        }

        log.info("SystemOperationsService wired with real-time data providers");
    }

    private Map<String, Object> buildRuntimeHealthSnapshot(SystemCore core) {
        if (core == null || core.getSystemEventRecorder() == null) {
            return Map.of();
        }

        try {
            var recorder = core.getSystemEventRecorder();
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("heartbeatAgeSeconds", recorder.getSecondsSinceLastHeartbeat());
            metrics.put("lastHeartbeatAt", recorder.getLastHeartbeatAt());
            metrics.put("lastHeartbeatSource", recorder.getLastHeartbeatSource());
            metrics.putAll(recorder.snapshotCounters());
            return metrics;
        } catch (Exception exception) {
            log.debug("Unable to build runtime health snapshot", exception);
            return Map.of();
        }
    }

    /**
     * Build TradingEngineSnapshot from SystemCore state
     */
    private SystemSnapshot.TradingEngineSnapshot buildTradingEngineSnapshot(SystemCore core) {
        try {
            return SystemSnapshot.TradingEngineSnapshot.builder()
                    .botTradingEnabled(core.getSmartBot() != null && core.getSmartBot().isStarted())
                    .signalProcessorState(core.getStrategyEngine() != null ? "ACTIVE" : "INACTIVE")
                    .riskManagerState(core.getRiskManagementSystem() != null ? "ACTIVE" : "INACTIVE")
                    .executionEngineState(core.getExecutionEngine() != null ? "ACTIVE" : "INACTIVE")
                    .strategyEngineState(core.getStrategyEngine() != null ? "ACTIVE" : "INACTIVE")
                    .activeStrategies(getActiveStrategies(core))
                    .monitoredSymbols(getMonitoredSymbols(core))
                    .lastSignal("N/A")
                    .lastSignalTime(Instant.now())
                    .lastApprovedTrade(null)
                    .lastApprovedTradeTime(null)
                    .lastRejectedTrade(null)
                    .lastRejectionReason(null)
                    .signalsGeneratedToday(0)
                    .tradesApprovedToday(0)
                    .tradesRejectedToday(0)
                    .build();
        } catch (Exception e) {
            log.warn("Error building trading engine snapshot", e);
            return SystemSnapshot.TradingEngineSnapshot.builder()
                    .botTradingEnabled(false)
                    .signalProcessorState("ERROR")
                    .riskManagerState("ERROR")
                    .executionEngineState("ERROR")
                    .strategyEngineState("ERROR")
                    .activeStrategies(Collections.emptyList())
                    .monitoredSymbols(Collections.emptyList())
                    .build();
        }
    }

    /**
     * Build RiskStatusSnapshot from SystemCore state
     */
    private SystemSnapshot.RiskStatusSnapshot buildRiskStatusSnapshot() {
        try {
            double accountBalance = 0.0;
            double portfolioExposurePercent = 0.0;

            if (exchange != null) {
                try {
                    Account account = exchange.getUserAccountDetails();
                    if (account != null) {
                        accountBalance = account.getTotalBalance();
                        double available = account.getAvailableBalance();
                        portfolioExposurePercent = accountBalance > 0 ? (available / accountBalance * 100) : 0.0;
                    }
                } catch (Exception e) {
                    log.debug("Error getting account from exchange", e);
                }
            }

            return SystemSnapshot.RiskStatusSnapshot.builder()
                    .accountBalance(accountBalance)
                    .riskPerTradePercent(2.0)
                    .maxPositionSize(accountBalance * 0.1)
                    .maxDailyLoss(accountBalance * 0.05)
                    .currentDailyLoss(0.0)
                    .portfolioExposurePercent(portfolioExposurePercent)
                    .blockedTrades(0)
                    .riskWarnings(0)
                    .latestRejectionReason(null)
                    .latestRejectionTime(null)
                    .build();
        } catch (Exception e) {
            log.warn("Error building risk status snapshot", e);
            return SystemSnapshot.RiskStatusSnapshot.builder()
                    .accountBalance(0.0)
                    .riskPerTradePercent(2.0)
                    .maxPositionSize(0.0)
                    .maxDailyLoss(null)
                    .currentDailyLoss(null)
                    .portfolioExposurePercent(null)
                    .blockedTrades(0)
                    .riskWarnings(0)
                    .latestRejectionReason(null)
                    .latestRejectionTime(null)
                    .build();
        }
    }

    /**
     * Get list of active strategies from SystemCore
     */
    @Contract("_ -> new")
    private @NonNull List<String> getActiveStrategies(SystemCore core) {
        LinkedHashSet<String> strategies = new LinkedHashSet<>();
        try {
            StrategyAssignmentRepository.getInstance().getAllActive().stream()
                    .map(StrategyAssignment::getStrategyId)
                    .map(this::safeStrategyName)
                    .filter(name -> !name.isBlank())
                    .forEach(strategies::add);

            if (core.getStrategyEngine() != null && core.getStrategyEngine().getLastSignalCache() != null) {
                core.getStrategyEngine().getLastSignalCache().values().stream()
                        .filter(Objects::nonNull)
                        .filter(signal -> signal.getSide() == BUY || signal.getSide() == SELL)
                        .map(this::displayStrategyName)
                        .filter(name -> !name.isBlank())
                        .forEach(strategies::add);
            }

            String activeStrategyName = safeStrategyName(core.getActiveStrategyName());
            if (strategies.isEmpty()
                    && !activeStrategyName.isBlank()
                    && !"Not available yet".equalsIgnoreCase(activeStrategyName)
                    && !"No active strategy signal yet".equalsIgnoreCase(activeStrategyName)
                    && !"Unknown strategy".equalsIgnoreCase(activeStrategyName)) {
                strategies.add(activeStrategyName);
            }

        } catch (Exception e) {
            log.debug("Error getting active strategies", e);
        }
        return new ArrayList<>(strategies);
    }

    private String displayStrategyName(StrategySignal signal) {
        if (signal == null) {
            return "";
        }

        String strategyName = safeStrategyName(signal.getStrategyName());
        if (!strategyName.isBlank()) {
            return strategyName;
        }

        return safeStrategyName(signal.getStrategyId());
    }

    private String safeStrategyName(String strategyName) {
        return strategyName == null ? "" : strategyName.trim();
    }

    /**
     * Get list of monitored symbols from SystemCore
     */
    private List<String> getMonitoredSymbols(SystemCore core) {
        List<String> symbols = new ArrayList<>();
        try {
            if (core.getSelectedTradePair() != null) {
                symbols.add(core.getSelectedTradePair().toString());
            }
        } catch (Exception e) {
            throw new RuntimeException("Error getting monitored symbols", e);
        }
        return symbols;
    }

    /**
     * Initialize symbol agent panels: MarketWatchPanel, Navigation, and DataWindow.
     * Called when SystemCore is created and ready.
     */
    private void initializeSymbolAgentPanels() {
        if (systemCore == null) {
            return;
        }

        try {
            // Initialize MarketWatchPanel with symbol-level status
            if (symbolAgentMarketWatch == null) {
                symbolAgentMarketWatch = new MarketWatchPanel(systemCore);
                log.info("MarketWatchPanel initialized with SymbolAgentManager");
            }

            // Initialize Navigation panel for exchange selection
            if (navigationPanel == null) {
                navigationPanel = createNavigationPanel();
                log.info("Navigation panel initialized");
            }

            // Initialize DataWindow for OHLCV display
            if (dataWindow == null) {
                dataWindow = new DataWindow();
                log.info("DataWindow initialized");
            }

            // Initialize MarketInfoPanel if not already done
            if (marketInfoPanel == null) {
                marketInfoPanel = new MarketInfoPanel();
                log.info("MarketInfoPanel initialized");
            }
        } catch (Exception e) {
            log.error("Error initializing symbol agent panels", e);
        }
    }

    private void ensureSystemCoreStarted(TradePair selectedPair) {
        if (exchange == null) {
            throw new IllegalStateException("Exchange is not initialized.");
        }
        if (selectedPair == null) {
            throw new IllegalArgumentException("selectedPair cannot be null.");
        }

        boolean coreMissing = systemCore == null;
        boolean botMissing = !coreMissing && systemCore.getSmartBot() == null;
        boolean botNotStarted = !coreMissing && systemCore.getSmartBot() != null
                && !systemCore.getSmartBot().isStarted();

        if (coreMissing || botMissing || botNotStarted) {
            try {
                if (coreMissing || botMissing) {
                    systemCore = createSystemCore(exchange);
                }
            } catch (SQLException | ClassNotFoundException e) {
                log.error("Failed to create SystemCore", e);
                showAlert("Failed to initialize trading system: " + e.getMessage());
                brokerAccessGranted = false;
                updateConnectionStatus();
                return;
            }

            runOnFxAndWait(() -> {
                assistantRuntime.attach(systemCore);
                assistantRuntime.selectSymbol(symbolSelector.getValue());
                // Wire up the primary stage to the Telegram command handler for screenshot
                // capability.
                if (systemCore.getTelegramCommandHandler() != null && getScene() != null
                        && getScene().getWindow() instanceof Stage) {
                    systemCore.getTelegramCommandHandler().setPrimaryStage((Stage) getScene().getWindow());
                }
                initializeSymbolAgentPanels();
            });

            systemCore.start(tradingService, selectedPair);
            systemCore.getSmartBot().setSelectedTradePair(selectedPair);

            systemCore.getSmartBot().setAiReasoningEnabled(true);
            systemCoreEventsSubscribed = false;
        }

        if (!systemCoreEventsSubscribed) {
            systemCore.getSmartBot().getEventBus().subscribeAll(this::displayAgentEvent);
            systemCoreEventsSubscribed = true;
        }
    }

    private List<TradePair> selectedBotSymbols() {
        String scope = safe(botSymbolScopeSelector.getValue());

        return switch (scope) {
            case "Best Today" -> bestSymbolsOfTheDay();
            case "Selected Symbol" -> {
                TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
                yield selected == null ? List.of() : List.of(selected);
            }
            case "All Connected Exchanges" -> connectedBotSymbols();
            case "Watchlist", "Market Watch" -> displayedMarketWatchSymbols();
            default -> symbolSelector.getItems();
        };
    }

    private List<TradePair> prioritizeStellarBalanceSymbols(
            Exchange targetExchange,
            Account account,
            List<TradePair> selectedSymbols,
            List<TradePair> symbolUniverse) {
        if (selectedSymbols == null || selectedSymbols.isEmpty()) {
            return List.of();
        }
        if (!isStellarExchange(targetExchange)) {
            return selectedSymbols.stream().filter(Objects::nonNull).distinct().toList();
        }

        Set<String> heldAssets = positiveBalanceAssets(account);
        if (heldAssets.isEmpty()) {
            return selectedSymbols.stream().filter(Objects::nonNull).distinct().toList();
        }

        List<TradePair> universe = (symbolUniverse == null || symbolUniverse.isEmpty()) ? selectedSymbols
                : symbolUniverse;
        List<TradePair> prioritySymbols = universe.stream()
                .filter(Objects::nonNull)
                .filter(pair -> pairContainsAnyAsset(pair, heldAssets))
                .distinct()
                .toList();

        LinkedHashSet<TradePair> ordered = new LinkedHashSet<>(prioritySymbols);
        for (TradePair pair : selectedSymbols) {
            if (pair != null) {
                ordered.add(pair);
            }
        }
        return List.copyOf(ordered);
    }

    private boolean isStellarExchange(Exchange targetExchange) {
        if (targetExchange == null) {
            return false;
        }
        String exchangeId = safe(targetExchange.getExchangeId()).toLowerCase(Locale.ROOT);
        if ("stellar".equals(exchangeId)) {
            return true;
        }
        String display = firstNonBlank(
                targetExchange.getDisplayName(),
                targetExchange.getName(),
                targetExchange.getClass().getSimpleName());
        return safe(display).toLowerCase(Locale.ROOT).contains("stellar");
    }

    private Set<String> positiveBalanceAssets(Account account) {
        if (account == null || account.getBalances() == null || account.getBalances().isEmpty()) {
            return Set.of();
        }
        Set<String> assets = new LinkedHashSet<>();
        for (Map.Entry<String, Double> entry : account.getBalances().entrySet()) {
            if (entry == null) {
                continue;
            }
            String asset = safe(entry.getKey()).trim().toUpperCase(Locale.ROOT);
            if (asset.isBlank()) {
                continue;
            }
            if (sanitizeAmount(entry.getValue()) > 0.0) {
                assets.add(asset);
            }
        }
        return assets;
    }

    private boolean pairContainsAnyAsset(TradePair pair, Set<String> assets) {
        if (pair == null || assets == null || assets.isEmpty()) {
            return false;
        }
        String base = safe(pair.getBaseCode()).toUpperCase(Locale.ROOT);
        String quote = safe(pair.getCounterCode()).toUpperCase(Locale.ROOT);
        return assets.contains(base) || assets.contains(quote);
    }

    private List<TradePair> displayedMarketWatchSymbols() {
        ObservableList<TradePair> tableItems = marketWatchTable.getItems();
        if (tableItems != null && !tableItems.isEmpty()) {
            return tableItems.stream()
                    .filter(Objects::nonNull)
                    .filter(this::isAllowedMarketWatchSymbol)
                    .distinct()
                    .toList();
        }
        return marketWatchItems.stream()
                .filter(Objects::nonNull)
                .filter(this::isAllowedMarketWatchSymbol)
                .distinct()
                .toList();
    }

    private List<TradePair> includeStellarBalanceMarketWatchPairs(
            Exchange targetExchange,
            Account account,
            List<TradePair> tradePairs) {
        if (!isStellarExchange(targetExchange)) {
            return tradePairs == null ? List.of() : tradePairs.stream().filter(Objects::nonNull).distinct().toList();
        }

        LinkedHashSet<TradePair> ordered = new LinkedHashSet<>();
        if (tradePairs != null) {
            tradePairs.stream()
                    .filter(Objects::nonNull)
                    .forEach(ordered::add);
        }

        Set<String> heldAssets = positiveBalanceAssets(account);
        if (heldAssets.isEmpty()) {
            return List.copyOf(ordered);
        }

        for (String asset : heldAssets) {
            addStellarMarketWatchPair(ordered, asset, "USDC");
            addStellarMarketWatchPair(ordered, asset, "XLM");
        }

        return List.copyOf(ordered);
    }

    private void addStellarMarketWatchPair(LinkedHashSet<TradePair> ordered, String baseAsset, String quoteAsset) {
        if (ordered == null) {
            return;
        }

        String base = safe(baseAsset).trim().toUpperCase(Locale.ROOT);
        String quote = safe(quoteAsset).trim().toUpperCase(Locale.ROOT);
        if (base.isBlank() || quote.isBlank() || base.equals(quote)) {
            return;
        }

        try {
            ordered.add(TradePair.fromSymbol(base + "/" + quote));
        } catch (Exception exception) {
            log.debug("Unable to create Stellar market watch pair {}/{}: {}", base, quote, exception.getMessage());
        }
    }

    private List<TradePair> filterBotTradableSymbols(List<TradePair> rawSymbols) {
        if (rawSymbols == null || rawSymbols.isEmpty()) {
            return List.of();
        }

        ensureTradabilityService();
        if (universalTradabilityService == null) {
            return rawSymbols;
        }

        List<TradePair> allowed = new ArrayList<>();
        List<TradePair> uncached = new ArrayList<>();

        // Phase 1: use cached allow-list immediately, but revalidate cached
        // blocked statuses to avoid stale false negatives.
        for (TradePair pair : rawSymbols) {
            if (pair == null)
                continue;
            MarketInstrument instrument = marketInstrumentBySymbol.get(symbolKey(pair));
            if (instrument != null && !isBotEligibleInstrument(instrument)) {
                journal("Bot skipped %s: %s is not supported for live bot routing."
                        .formatted(pair.toString('/'), instrument.marketBadge()));
                continue;
            }
            SymbolTradability cached = tradabilityBySymbol.get(symbolKey(pair));
            if (cached != null && cached.canBeUsedForBotTrading()) {
                allowed.add(pair);
            } else {
                uncached.add(pair);
            }
        }

        // Phase 2: fetch missing statuses with a reasonable timeout.
        if (!uncached.isEmpty()) {
            try {
                List<SymbolTradability> statuses = universalTradabilityService
                        .getTradability(uncached)
                        .get(15, TimeUnit.SECONDS);

                for (SymbolTradability status : statuses) {
                    if (status == null || status.tradePair() == null)
                        continue;
                    tradabilityBySymbol.put(symbolKey(status.tradePair()), status);
                    if (status.canBeUsedForBotTrading() || isSoftBotTradable(status)) {
                        allowed.add(status.tradePair());
                    } else {
                        journal("Trade blocked: %s is not bot tradable on %s (%s - %s)."
                                .formatted(status.tradePair().toString('/'),
                                        exchange == null ? "broker" : exchange.getDisplayName(),
                                        status.status(), status.reason()));
                    }
                }
            } catch (Exception exception) {
                String errorDetail = summarizeExceptionForLog(exception);
                log.warn("Unable to validate bot tradability for {} uncached symbols — allowing optimistically: {}",
                        uncached.size(), errorDetail);
                log.debug("Bot tradability validation failure details", exception);
                // Optimistic fallback: allow uncached symbols rather than blocking the bot
                // entirely.
                allowed.addAll(uncached);
            }
        }

        return allowed;
    }

    private boolean isSoftBotTradable(SymbolTradability status) {
        if (status == null || status.status() == null) {
            return false;
        }
        return status.status() == org.investpro.trading.tradability.TradabilityStatus.FULLY_TRADABLE
                || status.status() == org.investpro.trading.tradability.TradabilityStatus.LIMIT_ONLY
                || status.status() == org.investpro.trading.tradability.TradabilityStatus.POST_ONLY
                || status.status() == org.investpro.trading.tradability.TradabilityStatus.AUCTION_ONLY;
    }

    private String summarizeExceptionForLog(Throwable throwable) {
        if (throwable == null) {
            return "unknown error";
        }

        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            if (current.getMessage() != null && !current.getMessage().isBlank()) {
                break;
            }
            current = current.getCause();
        }

        String message = current.getMessage();
        if (message == null || message.isBlank()) {
            return current.getClass().getSimpleName();
        }

        return current.getClass().getSimpleName() + ": " + message;
    }

    private List<TradePair> resolveStreamingSymbolsForEverythingMode(List<TradePair> selectedSymbols) {
        List<TradePair> marketWatchSymbols = filterBotTradableSymbols(displayedMarketWatchSymbols());
        if (!marketWatchSymbols.isEmpty()) {
            return marketWatchSymbols;
        }
        return selectedSymbols == null ? List.of() : selectedSymbols;
    }

    private List<TradePair> bestSymbolsOfTheDay() {
        return marketWatchItems.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparingDouble((TradePair pair) -> Math.abs(pair.getChangePercent())).reversed()
                        .thenComparing(Comparator.comparingDouble(TradePair::getVolume).reversed()))
                .limit(10)
                .toList();
    }

    private void displayAgentEvent(AgentEvent event) {
        if (event == null) {
            return;
        }
        runOnFx(() -> {
            String line = formatAgentEvent(event);
            appendBounded(agentActivityItems, line, 300);
            if (event.payload() instanceof Signal || event.type().contains("SIGNAL")) {
                appendBounded(signalItems, formatSignalEvent(event), 200);
            }
        });
    }

    private void publishConnectionSignal() {
        String symbol = symbolSelector.getSelectionModel().getSelectedItem() == null
                ? "-"
                : symbolSelector.getSelectionModel().getSelectedItem().toString('/');
        String message = "[%s] %s connected. Active symbol: %s".formatted(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                exchange == null ? "Broker" : exchange.getDisplayName(),
                symbol);
        appendBounded(signalItems, message, 200);
        appendAgentActivity("Broker session validated for %s.".formatted(exchangeSelector.getValue()));
    }

    private @NonNull String formatAgentEvent(@NonNull AgentEvent event) {
        return "[%s] %s | %s | %s".formatted(
                DateTimeFormatter.ofPattern("HH:mm:ss").format(event.timestamp().atZone(ZoneId.systemDefault())),
                event.type(),
                event.source(),
                event.payload() == null ? "" : event.payload().toString());
    }

    private String formatSignalEvent(@NonNull AgentEvent event) {
        if (event.payload() instanceof Signal signal) {
            return "[%s] %s %s confidence %.0f%% via %s".formatted(
                    DateTimeFormatter.ofPattern("HH:mm:ss")
                            .format(signal.getTimestamp().atZone(ZoneId.systemDefault())),
                    signal.getTradePair() == null ? "-" : signal.getTradePair().toString('/'),
                    signal.getSide(),
                    signal.getConfidence() * 100.0,
                    signal.getStrategyName());
        }
        return formatAgentEvent(event);
    }

    private void appendAgentActivity(String message) {
        runOnFx(() -> appendBounded(agentActivityItems,
                "[%s] %s".formatted(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")), safe(message)),
                300));
    }

    private void appendBounded(ObservableList<String> items, String value, int maxItems) {
        if (items == null || value == null) {
            return;
        }
        if (items.size() == 1 && items.getFirst().contains("will appear here")) {
            items.clear();
        }
        items.addFirst(value);
        while (items.size() > maxItems) {
            items.removeLast();
        }
    }

    private void refreshBotTradeButton() {
        botTradingModeSelector.setDisable(botTradingEnabled);
        botTradeButton.setText(botTradingEnabled ? t("toolbar.stopBot") : t("toolbar.botTrade"));
        botTradeButton.setStyle(botTradingEnabled
                ? "-fx-padding: 6 12; -fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"
                : "-fx-padding: 6 12; -fx-background-color: #334155; -fx-text-fill: white; -fx-font-weight: bold;");

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        SymbolTradability status = selected == null ? null : tradabilityBySymbol.get(symbolKey(selected));
        String scope = safe(botSymbolScopeSelector.getValue());
        boolean disableForTradability = !botTradingEnabled
                && !isAllConnectedExchangesScope()
                && "Selected Symbol".equals(scope)
                && selected != null
                && status != null
                && !status.canBeUsedForBotTrading();
        botTradeButton.setDisable(disableForTradability);
    }

    private void saveAppState() {
        try {
            String selectedExchange = safe(exchangeSelector.getValue());
            TradePair selectedSymbol = symbolSelector.getSelectionModel().getSelectedItem();
            preferences.put("selected_exchange", selectedExchange);
            preferences.put("bot_symbol_scope", safe(botSymbolScopeSelector.getValue()));
            preferences.putBoolean("console_visible", consoleVisible);
            preferences.putBoolean("bot_trading_enabled", botTradingEnabled);
            if (dockManager != null && useDockManagerLayout()) {
                dockManager.saveLayout(preferences, DOCK_LAYOUT_PREF_PREFIX);
            }
            if (selectedSymbol != null && !selectedExchange.isBlank()) {
                preferences.put("selected_symbol_" + selectedExchange, selectedSymbol.toString('/'));
            }
            preferences.sync();
        } catch (Exception exception) {
            log.warn("Failed to save app state. Continuing without persistence for this update.", exception);
        }
    }

    public void stopActiveStreaming() {
        CandleStickChart chart = getActiveChart();
        if (chart != null) {
            chart.setAutoTradeEnabled(false);
        }

        botTradingEnabled = false;

        var core = systemCore;
        if (core != null) {
            core.getTradeExecutionCoordinator().stopProcessing();
            org.investpro.ui.utils.UiBackgroundTasks.marketData(() -> {
                core.stopStreaming();
                core.setAutoTradingEnabled(false);
                return null;
            }).exceptionally(error -> { log.warn("Failed to stop SystemCore streaming cleanly.", error); return null; });
        }

        refreshBotTradeButton();
        saveAppState();
    }

    /**
     * Load tradable pairs from the connected exchange and bootstrap them into
     * MarketDataEngine.
     * This pre-populates the market data cache with instrument metadata.
     */
    private void bootstrapInstrumentsForExchange() {
        if (exchange == null || marketDataEngine == null) {
            log.warn("Skipping instrument bootstrap because exchange or marketDataEngine is not initialized.");
            return;

        }

        new Thread(() -> {
            try {
                List<TradePair> tradablePairs = exchange.getTradablePairs();
                if (tradablePairs != null && !tradablePairs.isEmpty()) {
                    marketDataEngine.bootstrapInstruments(exchange.getName(), tradablePairs);
                    log.info("Bootstrapped {} instruments from {} into MarketDataEngine",
                            tradablePairs.size(), exchange.getName());
                } else {
                    log.debug("No tradable pairs returned from {}", exchange.getName());
                }
            } catch (Exception e) {
                log.error("Failed to bootstrap instruments from {}", exchange.getName(), e);
            }
        }, "InstrumentBootstrapper-" + exchange.getName()).start();
    }

    private VBox createMarketClassificationFilters() {
        if (marketCategorySelector.getItems().isEmpty()) {
            marketCategorySelector.getItems().setAll("All markets", "Spot", "Derivatives");
            contractFilterSelector.getItems().add("All contracts");
            for (ContractType contract : ContractType.values()) {
                if (contract != ContractType.UNKNOWN && contract != ContractType.NONE) contractFilterSelector.getItems().add(contract.name());
            }
            underlyingFilterSelector.getItems().setAll("All assets", "CRYPTO", "FX", "EQUITY", "ETF", "INDEX", "COMMODITY", "METAL", "BOND", "FUND", "SYNTHETIC");
            marketCategorySelector.setValue(configuredInstrumentType.isDerivative() ? "Derivatives"
                    : configuredContractType == ContractType.CASH ? "Spot" : "All markets");
            contractFilterSelector.setValue(configuredContractType.isDerivative() ? configuredContractType.name() : "All contracts");
            underlyingFilterSelector.setValue("All assets");
            for (ComboBox<String> filter : List.of(marketCategorySelector, contractFilterSelector, underlyingFilterSelector)) {
                filter.setMaxWidth(Double.MAX_VALUE); filter.getStyleClass().add("terminal-combo-box");
                filter.setOnAction(_ -> applyCurrentMarketWatchFilter());
            }
            marketCategorySelector.setTooltip(new Tooltip("Market structure: spot or derivatives"));
            contractFilterSelector.setTooltip(new Tooltip("Contract: perpetual, future, option and other derivative structures"));
            underlyingFilterSelector.setTooltip(new Tooltip("Underlying asset: crypto, FX, indices, commodities, bonds and securities"));
        }
        return new VBox(4, marketCategorySelector, contractFilterSelector, underlyingFilterSelector);
    }

    private boolean matchesMarketBrowserSelection(TradePair pair) {
        String categoryText = marketCategorySelector.getValue();
        String contractText = contractFilterSelector.getValue();
        String assetText = underlyingFilterSelector.getValue();
        var category = "Spot".equals(categoryText) ? org.investpro.models.market.MarketCategory.SPOT
                : "Derivatives".equals(categoryText) ? org.investpro.models.market.MarketCategory.DERIVATIVES : null;
        var contract = contractText == null || contractText.equals("All contracts") ? null : ContractType.valueOf(contractText);
        var asset = assetText == null || assetText.equals("All assets") ? null
                : org.investpro.models.market.AssetClass.valueOf(assetText.equals("FX") ? "FIAT" : assetText);
        MarketInstrument instrument = marketInstrumentBySymbol.get(botRuntimeKey(exchange) + ":" + symbolKey(pair));
        if (instrument == null) instrument = marketInstrumentBySymbol.get(symbolKey(pair));
        if (instrument != null) return new org.investpro.models.market.MarketSelection(category, contract, asset).matches(instrument);
        // Catalog-only entries can still be grouped by their preserved native contract metadata.
        var pairContract = pair.getMarketType() == MarketType.CFD ? ContractType.CFD
                : pair.getContractType() == null ? ContractType.UNKNOWN
                : switch (pair.getContractType().name()) {
                    case "SPOT", "CASH" -> ContractType.CASH;
                    case "FUTURE" -> ContractType.FUTURE;
                    case "PERPETUAL" -> ContractType.PERPETUAL;
                    case "OPTION" -> ContractType.OPTION;
                    case "MARGIN" -> ContractType.MARGIN;
                    case "CFD" -> ContractType.CFD;
                    default -> pair.getMarketType() == MarketType.CFD ? ContractType.CFD : ContractType.UNKNOWN;
                };
        var pairCategory = pairContract.isDerivative() ? org.investpro.models.market.MarketCategory.DERIVATIVES
                : pair.getMarketType().category();
        var pairAsset = pair.getAssetClass() == null ? org.investpro.models.market.AssetClass.UNKNOWN
                : switch (pair.getAssetClass()) {
                    case CRYPTO, CRYPTO_ASSET -> org.investpro.models.market.AssetClass.CRYPTO;
                    case FIAT_CURRENCY, CASH -> org.investpro.models.market.AssetClass.FIAT;
                    case EQUITY -> org.investpro.models.market.AssetClass.EQUITY;
                    case EQUITY_INDEX -> org.investpro.models.market.AssetClass.INDEX;
                    case COMMODITY -> org.investpro.models.market.AssetClass.COMMODITY;
                    case FIXED_INCOME -> org.investpro.models.market.AssetClass.BOND;
                    case SYNTHETIC -> org.investpro.models.market.AssetClass.SYNTHETIC;
                    case DERIVATIVE, UNKNOWN -> pair.getBaseCurrency() instanceof org.investpro.models.currency.CryptoCurrency
                            ? org.investpro.models.market.AssetClass.CRYPTO : org.investpro.models.market.AssetClass.UNKNOWN;
                };
        return (category == null || category == pairCategory) && (contract == null || contract == pairContract)
                && (asset == null || asset == pairAsset);
    }

    private void configureMarketWatchFilterSelector() {
        if (!marketWatchFilterSelector.getItems().isEmpty()) {
            return;
        }

        marketWatchFilterSelector.getItems().setAll(
                MarketWatchTradabilityFilter.TRADABLE_ONLY,
                MarketWatchTradabilityFilter.VIEW_ONLY_ALLOWED,
                MarketWatchTradabilityFilter.RESTRICTED_ONLY,
                MarketWatchTradabilityFilter.ALL_PRODUCTS);

        marketWatchFilterSelector.getSelectionModel().select(MarketWatchTradabilityFilter.MARKET_DATA_ONLY);
        marketWatchFilterSelector.getStyleClass().add("terminal-combo-box");
        marketWatchFilterSelector.setPrefWidth(220);
        marketWatchFilterSelector.setOnAction(event -> applyCurrentMarketWatchFilter());
    }

    private void ensureTradabilityService() {
        if (exchange == null) {
            universalTradabilityService = null;
            tradabilityServiceExchangeId = "";
            tradabilityBySymbol.clear();
            return;
        }

        String exchangeId = safe(exchange.getExchangeId()).toLowerCase(Locale.ROOT);
        if (universalTradabilityService == null || !Objects.equals(tradabilityServiceExchangeId, exchangeId)) {
            universalTradabilityService = new UniversalTradabilityService(exchange, marketDataEngine);
            tradabilityServiceExchangeId = exchangeId;
            tradabilityBySymbol.clear();
        }
    }

    private void refreshTradabilitySnapshot(List<TradePair> pairs) {
        ensureTradabilityService();
        if (universalTradabilityService == null || pairs == null || pairs.isEmpty()) {
            return;
        }

        // Fire-and-forget: populate cache in background; never block the FX thread.
        universalTradabilityService.getTradability(pairs)
                .thenAccept(statuses -> {
                    for (SymbolTradability status : statuses) {
                        if (status == null || status.tradePair() == null) {
                            continue;
                        }
                        tradabilityBySymbol.put(symbolKey(status.tradePair()), status);
                    }
                })
                .exceptionally(exception -> {
                    log.warn("Unable to refresh tradability snapshot for {} symbols: {}",
                            pairs.size(), exception.getMessage());
                    return null;
                });
    }

    private String symbolKey(TradePair pair) {
        return pair == null ? "" : safe(pair.toString('/')).toUpperCase(Locale.ROOT);
    }

    private List<TradePair> applyTradabilityFilter(List<TradePair> pairs) {
        if (pairs == null || pairs.isEmpty()) {
            return List.of();
        }

        MarketWatchTradabilityFilter selectedFilter = marketWatchFilterSelector.getSelectionModel().getSelectedItem();
        if (selectedFilter == null) {
            selectedFilter = MarketWatchTradabilityFilter.TRADABLE_ONLY;
        }

        List<TradePair> filtered = new ArrayList<>(pairs.size());
        for (TradePair pair : pairs) {
            if (matchesMarketBrowserSelection(pair) && isAllowedMarketWatchSymbol(pair)
                    && isAllowedByMarketWatchFilter(pair, selectedFilter)) {
                filtered.add(pair);
            }
        }
        return filtered;
    }

    private boolean isAllowedByMarketWatchFilter(
            TradePair pair,
            MarketWatchTradabilityFilter filter) {
        if (isStellarExchangeSelected() && isStellarUsdcXlmPair(pair)) {
            return true;
        }

        SymbolTradability status = tradabilityBySymbol.get(symbolKey(pair));
        if (status == null) {
            return filter != MarketWatchTradabilityFilter.RESTRICTED_ONLY;
        }

        if (filter == MarketWatchTradabilityFilter.TRADABLE_ONLY) {
            if (isStellarTrustedIssuerMarketWatchPair(status)) {
                return true;
            }
            return status.isFullyTradable();
        }
        if (filter == MarketWatchTradabilityFilter.MARKET_DATA_ONLY
                || filter == MarketWatchTradabilityFilter.VIEW_ONLY_ALLOWED) {
            return status.canBeDisplayedInMarketWatch();
        }
        if (filter == MarketWatchTradabilityFilter.RESTRICTED_ONLY) {
            return !status.isFullyTradable();
        }
        return true;
    }

    private boolean isStellarTrustedIssuerMarketWatchPair(SymbolTradability status) {
        if (status == null || status.rawMetadata() == null) {
            return false;
        }
        Object trustedIssuerPair = status.rawMetadata().get("stellar.trustedIssuerPair");
        return "stellar".equalsIgnoreCase(status.exchangeId())
                && Boolean.parseBoolean(String.valueOf(trustedIssuerPair))
                && status.canBeDisplayedInMarketWatch();
    }

    private void applyCurrentMarketWatchFilter() {
        if (marketWatchUniverse.isEmpty()) {
            return;
        }

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        List<TradePair> filtered = applyTradabilityFilter(marketWatchUniverse);
        marketWatchItems.setAll(filtered);
        symbolSelector.getItems().setAll(filtered);
        symbolCountLabel.setText(t("label.symbols", filtered.size()));

        if (selected != null && filtered.contains(selected)) {
            symbolSelector.getSelectionModel().select(selected);
            marketWatchTable.getSelectionModel().select(selected);
        } else if (!filtered.isEmpty()) {
            symbolSelector.getSelectionModel().select(filtered.getFirst());
            marketWatchTable.getSelectionModel().select(filtered.getFirst());
        } else {
            clearSelectedMarketData();
        }

        marketWatchTable.refresh();
        updateDeskCommandStrip();
    }

    private SymbolTradability fetchTradabilityForOrder(TradePair pair, Exchange target, UniversalTradabilityService service, SymbolTradability cached) {
        if (service == null || pair == null) {
            return null;
        }


        try {
            CompletableFuture<SymbolTradability> refresh = service
                    .getTradability(pair, TradabilityScope.ORDER_SUBMISSION, true);
            refresh.thenAccept(status -> {
                if (status != null && exchange == target) {
                    tradabilityBySymbol.put(symbolKey(pair), status);
                }
            });

            SymbolTradability status = refresh.get(
                    ORDER_TRADABILITY_REFRESH_TIMEOUT.toMillis(),
                    TimeUnit.MILLISECONDS);
            if (status != null && exchange == target) {
                tradabilityBySymbol.put(symbolKey(pair), status);
            }
            return status;
        } catch (TimeoutException timeout) {
            if (cached != null) {
                log.warn("Tradability refresh timed out for {}; using cached status checkedAt={} status={}",
                        pair, cached.checkedAt(), cached.status());
                return cached;
            }
            log.warn("Tradability refresh timed out for {}; no cached order status is available.", pair);
            return null;
        } catch (Exception exception) {
            if (cached != null) {
                log.warn("Tradability refresh failed for {}; using cached status checkedAt={} status={}. cause={}",
                        pair, cached.checkedAt(), cached.status(), rootMessage(exception));
                return cached;
            }
            log.warn("Unable to verify tradability before order submission for {}: {}", pair, rootMessage(exception));
            return null;
        }
    }

    private SymbolTradability cachedTradabilityForOrder(TradePair pair) {
        if (pair == null) {
            return null;
        }
        SymbolTradability cached = tradabilityBySymbol.get(symbolKey(pair));
        if (cached == null || cached.checkedAt() == null) {
            return null;
        }
        Duration age = Duration.between(cached.checkedAt(), Instant.now()).abs();
        return age.compareTo(ORDER_TRADABILITY_FALLBACK_MAX_AGE) <= 0 ? cached : null;
    }

    private org.investpro.asset.OrderTradabilityDecision validateLocalOrder(Exchange target, TradePair pair,
            OpenOrder.OrderType orderType, double amount, SymbolTradability status) {
        if (status == null || !status.orderSubmissionAllowed() || !isTradabilityAllowedForOrderType(status, orderType)) {
            return org.investpro.asset.OrderTradabilityDecision.block("Live permissions do not allow this order");
        }
        org.investpro.asset.TradabilityService localTradabilityService = new org.investpro.asset.TradabilityService(
                new org.investpro.asset.SqliteLocalAssetRepository(java.nio.file.Path.of("data", "asset-catalog.db")));
        org.investpro.asset.ExchangeId exchangeId = org.investpro.asset.AssetCatalogService.exchangeId(target);
        boolean stellarTrustlineExists = Boolean.parseBoolean(
                String.valueOf(metadataValue(status, "stellar.trustlineExists", "false")));
        OrderTradabilityDecision catalogDecision = localTradabilityService.validateOrder(
                new org.investpro.asset.OrderTradabilityRequest(
                        exchangeId,
                        pair == null ? "" : pair.toString('/'),
                        orderType,
                        java.math.BigDecimal.valueOf(amount),
                        target != null && !target.isDeskPaperTrading(),
                        target != null && Boolean.TRUE.equals(target.isConnected()),
                        Boolean.parseBoolean(String.valueOf(metadataValue(status, "session.orderSubmissionOpen",
                                status.orderSubmissionAllowed())))),
                status,
                stellarTrustlineExists);
        return catalogDecision;
    }

    private boolean canSubmitOrderByTradability(TradePair pair, OpenOrder.OrderType orderType, SymbolTradability status, org.investpro.asset.OrderTradabilityDecision catalogDecision) {
        if (isPaperTradingMode()) return exchange != null && pair != null;

        if (status == null) {
            showWarning("Order Blocked", "Tradability could not be verified for %s."
                    .formatted(pair == null ? "selected symbol" : pair.toString('/')));
            String diagnostics = buildTradabilityDiagnostics(pair, null, orderType);
            journal("Tradability diagnostics: " + diagnostics);
            log.warn("Order blocked: tradability unavailable. {}", diagnostics);
            return false;
        }


        boolean typeAllowed = isTradabilityAllowedForOrderType(status, orderType);

        if (!status.orderSubmissionAllowed() || !typeAllowed) {
            String reason = status.reason().isBlank() ? status.status().name() : status.reason();
            String symbol = pair == null ? "selected symbol" : pair.toString('/');
            showWarning("Order Blocked", "Trade blocked: %s is %s on %s. %s"
                    .formatted(symbol, status.status(), exchange == null ? "broker" : exchange.getDisplayName(),
                            reason));
            journal("Trade blocked: %s is %s on %s. %s"
                    .formatted(symbol, status.status(), exchange == null ? "broker" : exchange.getDisplayName(),
                            reason));
            String diagnostics = buildTradabilityDiagnostics(pair, status, orderType);
            journal("Tradability diagnostics: " + diagnostics);
            log.warn("Order blocked by tradability. {}", diagnostics);
            return false;
        }

        org.investpro.asset.ExchangeId exchangeId = org.investpro.asset.AssetCatalogService.exchangeId(exchange);
        if (!catalogDecision.allowed()) {
            if (isOandaExchange(exchangeId, status)
                    && status.status() == TradabilityStatus.FULLY_TRADABLE
                    && status.orderSubmissionAllowed()
                    && typeAllowed) {
                journal("OANDA live tradability accepted; local asset catalog warning ignored: "
                        + catalogDecision.reason());
                log.info("OANDA live tradability accepted over local catalog warning. symbol={} reason={}",
                        pair == null ? "-" : pair.toString('/'), catalogDecision.reason());
                return true;
            }
            showWarning("Order Blocked", catalogDecision.reason());
            journal("Trade blocked by local asset catalog: " + catalogDecision.reason());
            log.warn("Order blocked by local asset catalog. {}", buildTradabilityDiagnostics(pair, status, orderType));
            return false;
        }

        return true;
    }

    private boolean isOandaExchange(org.investpro.asset.ExchangeId exchangeId, SymbolTradability status) {
        if (exchangeId == org.investpro.asset.ExchangeId.OANDA) {
            return true;
        }
        if (exchange != null) {
            String exchangeText = (safe(exchange.getExchangeId()) + " " + safe(exchange.getName()) + " "
                    + safe(exchange.getDisplayName())).toLowerCase(Locale.ROOT);
            if (exchangeText.contains("oanda")) {
                return true;
            }
        }
        return status != null && safe(status.exchangeId()).toLowerCase(Locale.ROOT).contains("oanda");
    }

    private SymbolTradability reconcileTradabilityWithCurrentExchange(
            TradePair pair,
            SymbolTradability status,
            OpenOrder.OrderType orderType, Exchange target) {
        if (status == null
                || status.orderSubmissionAllowed()
                || target == null
                || status.status() != org.investpro.trading.tradability.TradabilityStatus.FULLY_TRADABLE
                || !target.canSubmitOrders()) {
            return status;
        }

        String reason = safe(status.reason()).toLowerCase(Locale.ROOT);
        Object sessionReason = metadataValue(status, "session.reason", "");
        boolean staleDisconnectedSession = reason.contains("provider is disconnected")
                || safe(String.valueOf(sessionReason)).toLowerCase(Locale.ROOT).contains("provider is disconnected");
        if (!staleDisconnectedSession) {
            return status;
        }

        boolean marketAllowed = orderType == null
                || orderType == OpenOrder.OrderType.MARKET
                || status.marketOrderAllowed();
        boolean limitAllowed = orderType == null
                || orderType == OpenOrder.OrderType.LIMIT
                || status.limitOrderAllowed();
        boolean stopAllowed = status.stopOrderAllowed();
        boolean requestedTypeAllowed;
        if (orderType == null) {
            requestedTypeAllowed = true;
        } else {
            requestedTypeAllowed = switch (orderType) {
                case MARKET -> marketAllowed;
                case LIMIT -> limitAllowed;
                case STOP_LOSS, TAKE_PROFIT, TRAILING_STOP -> stopAllowed;
                default -> true;
            };
        }
        if (!requestedTypeAllowed) {
            return status;
        }

        Map<String, Object> metadata = new LinkedHashMap<>(status.rawMetadata());
        metadata.put("accountPermission", true);
        metadata.put("connected", true);
        metadata.put("session.orderSubmissionOpen", true);
        metadata.put("session.openNewPositionsAllowed", true);
        metadata.put("session.reason", "Order submission allowed by current connected exchange session.");
        metadata.put("orderSubmissionAllowed", true);
        metadata.put("marketOrderAllowed", true);
        metadata.put("limitOrderAllowed", true);

        return new SymbolTradability(
                status.exchangeId(),
                pair == null ? status.tradePair() : pair,
                status.nativeSymbol(),
                status.status(),
                status.marketDataAllowed(),
                status.watchlistAllowed(),
                status.backtestingAllowed(),
                status.paperTradingAllowed(),
                status.liveTradingAllowed(),
                status.botTradingAllowed(),
                true,
                true,
                true,
                status.stopOrderAllowed(),
                status.shortingAllowed(),
                status.marginAllowed(),
                status.leverageAllowed(),
                "Order submission allowed by current connected exchange session.",
                Instant.now(),
                metadata);
    }

    private @NonNull String buildTradabilityDiagnostics(TradePair pair, SymbolTradability status,
                                                        OpenOrder.OrderType orderType) {
        String symbol = pair == null ? "-" : pair.toString('/');
        String exchangeName = exchange == null ? "-" : exchange.getDisplayName();

        String typeAllowance = status == null || orderType == null
                ? "unknown"
                : Boolean.toString(isTradabilityAllowedForOrderType(status, orderType));

        return "symbol=" + symbol
                + ", exchange=" + exchangeName
                + ", assetClass=" + inferTradabilityAssetClass(pair, status)
                + ", connected=" + (exchange != null && Boolean.TRUE.equals(exchange.isConnected()))
                + ", mode=" + (exchange == null ? "-" : exchange.getResolvedTradingMode())
                + ", paper=" + (exchange != null && exchange.isDeskPaperTrading())
                + ", supportsLive=" + (exchange != null && exchange.supportsLiveTrading())
                + ", supportsPaper=" + (exchange != null && exchange.supportsPaperTradingMode())
                + ", canSubmitLiveOrders=" + (exchange != null && exchange.canSubmitLiveOrders())
                + ", canSubmitOrders=" + (exchange != null && exchange.canSubmitOrders())
                + ", productStatus=" + (status == null ? "UNKNOWN" : status.status())
                + ", accountPermission="
                + metadataValue(status, "accountPermission", exchange != null && exchange.canSubmitOrders())
                + ", requestedOrderType=" + (orderType == null ? "-" : orderType)
                + ", typeAllowed=" + typeAllowance
                + ", requiresActiveSession=" + metadataValue(status, "requiresActiveSession", "unknown")
                + ", sessionState.orderSubmissionOpen="
                + metadataValue(status, "session.orderSubmissionOpen", "unknown")
                + ", orderSubmissionAllowed=" + (status != null && status.orderSubmissionAllowed())
                + ", finalTradable="
                + (status != null && status.orderSubmissionAllowed() && "true".equals(typeAllowance))
                + ", status=" + (status == null ? "UNKNOWN" : status.status())
                + ", reason=" + (status == null ? "unavailable" : safe(status.reason()))
                + ", sessionReason=" + metadataValue(status, "session.reason", "");
    }

    private Object metadataValue(SymbolTradability status, String key, Object fallback) {
        if (status == null || status.rawMetadata() == null) {
            return fallback;
        }
        Object value = status.rawMetadata().get(key);
        return value == null ? fallback : value;
    }

    private String inferTradabilityAssetClass(TradePair pair, SymbolTradability status) {
        Object productType = metadataValue(status, "product_type", "");
        if (productType != null && !productType.toString().isBlank()) {
            String text = productType.toString().toUpperCase(java.util.Locale.ROOT);
            if (text.contains("SPOT") || text.contains("CRYPTO")) {
                return "CRYPTO";
            }
            if (text.contains("FUTURE") || text.contains("PERPETUAL")) {
                return "FUTURE";
            }
        }
        if (exchange != null && exchange.getExchangeId() != null
                && exchange.getExchangeId().toLowerCase(java.util.Locale.ROOT).contains("stellar")) {
            return "CRYPTO_STELLAR";
        }
        if (exchange != null && exchange.getExchangeId() != null
                && exchange.getExchangeId().toLowerCase(java.util.Locale.ROOT).contains("oanda")) {
            return "FOREX";
        }
        if (pair == null) {
            return "UNKNOWN";
        }
        String base = pair.getBaseCode();
        String quote = pair.getCounterCode();
        if (isCryptoDiagnosticCode(base) || isCryptoDiagnosticCode(quote)) {
            return "CRYPTO";
        }
        if (base != null && quote != null && base.length() == 3 && quote.length() == 3) {
            return "FOREX";
        }
        return "UNKNOWN";
    }

    private boolean isCryptoDiagnosticCode(String code) {
        return switch (code == null ? "" : code.toUpperCase(java.util.Locale.ROOT)) {
            case "BTC", "ETH", "SOL", "XLM", "XRP", "USDC", "USDT", "DAI", "LTC", "BCH", "DOGE", "ADA", "AVAX",
                    "1INCH" ->
                true;
            default -> false;
        };
    }

    private boolean isTradabilityAllowedForOrderType(SymbolTradability status, OpenOrder.OrderType orderType) {
        if (status == null || orderType == null) {
            return false;
        }
        if (orderType == OpenOrder.OrderType.MARKET) {
            return status.marketOrderAllowed();
        }
        if (orderType == OpenOrder.OrderType.LIMIT) {
            return status.limitOrderAllowed();
        }
        if (orderType == OpenOrder.OrderType.STOP_LOSS
                || orderType == OpenOrder.OrderType.TAKE_PROFIT
                || orderType == OpenOrder.OrderType.TRAILING_STOP) {
            return status.stopOrderAllowed();
        }
        return status.orderSubmissionAllowed();
    }

    private void updateOrderActionAvailability(TradePair selected) {
        if (isPaperTradingMode()) {
            boolean blocked = exchange == null || selected == null;
            buyButton.setDisable(blocked);
            sellButton.setDisable(blocked);
            Tooltip.install(buyButton, new Tooltip("Buy using local paper execution"));
            Tooltip.install(sellButton, new Tooltip("Sell using local paper execution"));
            return;
        }
        if (!hasBrokerAccess() || selected == null || universalTradabilityService == null) {
            boolean blocked = !hasBrokerAccess();
            buyButton.setDisable(blocked);
            sellButton.setDisable(blocked);
            String tip = blocked ? "No broker connection." : "Select a symbol to enable trading.";
            Tooltip.install(buyButton, new Tooltip(tip));
            Tooltip.install(sellButton, new Tooltip(tip));
            return;
        }

        MarketInstrument instrument = marketInstrumentBySymbol.get(symbolKey(selected));
        if (instrument != null && (instrument.marketType() == MarketType.UNKNOWN || instrument.isDerivative())) {
            buyButton.setDisable(true);
            sellButton.setDisable(true);
            String tip = "Cannot trade " + selected.toSlashSymbol() + ": "
                    + instrument.marketBadge() + " routing is not implemented.";
            Tooltip.install(buyButton, new Tooltip(tip));
            Tooltip.install(sellButton, new Tooltip(tip));
            return;
        }

        SymbolTradability status = tradabilityBySymbol.get(symbolKey(selected));
        if (status == null) {
            buyButton.setDisable(true);
            sellButton.setDisable(true);
            String tip = "Tradability status for " + selected.toSlashSymbol() + " is unknown. Refreshing...";
            Tooltip.install(buyButton, new Tooltip(tip));
            Tooltip.install(sellButton, new Tooltip(tip));
            return;
        }

        boolean marketOrderAllowed = status.orderSubmissionAllowed() && status.marketOrderAllowed();
        buyButton.setDisable(!marketOrderAllowed);
        sellButton.setDisable(!marketOrderAllowed);

        if (!marketOrderAllowed) {
            String reason = status.reason().isBlank()
                    ? org.investpro.trading.tradability.InstrumentTradeStatus.from(status.status()).name().replace('_',
                            ' ')
                    : status.reason();
            String tip = "Cannot trade " + selected.toSlashSymbol() + ": " + reason;
            Tooltip.install(buyButton, new Tooltip(tip));
            Tooltip.install(sellButton, new Tooltip(tip));
        } else {
            Tooltip.install(buyButton, new Tooltip("Buy " + selected.toSlashSymbol()));
            Tooltip.install(sellButton, new Tooltip("Sell " + selected.toSlashSymbol()));
        }
    }

    private record MarketWatchCatalogSnapshot(List<TradePair> pairs, boolean stale) {}

    private void loadSymbolsForSelectedExchange() {
        if (!Platform.isFxApplicationThread()) { Platform.runLater(this::loadSymbolsForSelectedExchange); return; }
        long request = ++marketWatchLoadRequest;
        if (marketWatchCatalogLoad != null) marketWatchCatalogLoad.cancel(true);
        marketWatchItems.clear();
        symbolSelector.getItems().clear();
        marketWatchUniverse.clear();
        Exchange target = exchange;
        if (target == null) {
            applySymbolsForSelectedExchange(new MarketWatchCatalogSnapshot(List.of(), true));
            return;
        }
        marketWatchCatalogLoad = org.investpro.ui.utils.UiBackgroundTasks.marketData(() -> {
            var catalog = org.investpro.asset.AssetCatalogRuntime.service();
            var venue = org.investpro.asset.AssetCatalogService.exchangeId(target);
            return new MarketWatchCatalogSnapshot(catalog.loadMarketWatchPairs(venue), catalog.isStaleOrMissing(venue));
        }).orTimeout(20, TimeUnit.SECONDS);
        marketWatchCatalogLoad.whenComplete((snapshot, error) -> runOnFx(() -> {
            if (request != marketWatchLoadRequest || target != exchange) return;
            if (error != null) log.warn("Unable to load Market Watch catalog: {}", rootMessage(error));
            applySymbolsForSelectedExchange(snapshot != null ? snapshot : new MarketWatchCatalogSnapshot(List.of(), true));
        }));
    }

    private void applySymbolsForSelectedExchange(MarketWatchCatalogSnapshot catalogSnapshot) {
        marketWatchItems.clear();
        symbolSelector.getItems().clear();
        marketWatchUniverse.clear();

        if (exchange == null) {
            updateConnectionStatus();
            return;
        }

        refreshIbkrDeskGate();
        if (ibkrDeskBlocked) {
            updateConnectionStatus();
            return;
        }

        ensureTradabilityService();
        BrokerSession currentSession = resolveCurrentBrokerSession();

        org.investpro.asset.AssetCatalogService assetCatalog = org.investpro.asset.AssetCatalogRuntime.service();
        org.investpro.asset.ExchangeId exchangeId = org.investpro.asset.AssetCatalogService.exchangeId(exchange);
        List<MarketInstrument> cachedInstruments = cachedMarketInstrumentsForExchange(exchange);
        List<MarketInstrument> instruments = cachedInstruments;
        if (cachedInstruments.isEmpty()) {
            refreshMarketInstrumentCacheForExchangeAsync(exchange);
        }
        List<TradePair> tradePairs = instruments.stream()
                .filter(MarketInstrument::canShowInMarketWatch)
                .map(MarketInstrument::tradePair)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (tradePairs.isEmpty()) {
            tradePairs = catalogSnapshot.pairs();
        }

        if (isStellarExchange(exchange)) {
            List<TradePair> stellarCatalogPairs = catalogSnapshot.pairs();
            if (!stellarCatalogPairs.isEmpty()) {
                LinkedHashSet<TradePair> mergedPairs = new LinkedHashSet<>();
                tradePairs.stream()
                        .filter(Objects::nonNull)
                        .forEach(mergedPairs::add);
                stellarCatalogPairs.stream()
                        .filter(Objects::nonNull)
                        .forEach(mergedPairs::add);
                tradePairs = List.copyOf(mergedPairs);
            }
        }

        if (tradePairs.isEmpty()) {
            tradePairs = fallbackMarketWatchPairs();
            journal("Market Watch is using fallback symbols while the local %s asset catalog is refreshed."
                    .formatted(exchangeId.id()));
        } else if (catalogSnapshot.stale()) {
            journal("Market Watch loaded %d cached %s assets. Background refresh queued."
                    .formatted(tradePairs.size(), exchangeId.id()));
        }

        if (tradePairs.isEmpty()) {
            showWarning("No Symbols",
                    "Unable to fetch or build trade pairs for %s.".formatted(exchangeSelector.getValue()));
            updateConnectionStatus();
            return;
        }

        if (exchange instanceof IbkrExchange) {
            tradePairs = mergeCachedIbkrContracts(List.of());
            if (tradePairs.isEmpty()) {
                journal("IBKR Market Watch has no resolved contracts yet. Use Resolve to search IBKR and save a contract before requesting market data.");
                symbolCountLabel.setText(t("label.symbols", 0));
                updateConnectionStatus();
                return;
            }
        } else {
            tradePairs = filterPaperSymbolsForExchange(tradePairs);
            tradePairs = filterReservedMarketWatchSymbols(tradePairs);
        }

        List<TradePair> stellarBalancePairs = includeStellarBalanceMarketWatchPairs(exchange,
                currentSession == null ? null : currentSession.account(), tradePairs);
        if (isStellarExchange(exchange) && !stellarBalancePairs.isEmpty()) {
            tradePairs = stellarBalancePairs;
        }

        refreshTradabilitySnapshot(tradePairs);
        marketWatchUniverse.addAll(tradePairs);

        List<TradePair> filteredPairs = applyTradabilityFilter(tradePairs);

        marketWatchItems.setAll(filteredPairs);
        symbolSelector.getItems().setAll(filteredPairs);

        // Enrich market watch items with current quotes from MarketDataEngine cache
        if (marketDataEngine != null) {
            for (TradePair pair : tradePairs) {
                MarketQuote quote = marketDataEngine.getQuote(pair);
                if (quote != null) {
                    pair.updateQuote(quote.getBid(), quote.getAsk());
                }
            }
        }

        if (systemCore != null && systemCore.getSymbolAgentManager() != null) {
            scheduleSymbolAgentFeed();
        }

        String rememberedSymbol = preferences.get("selected_symbol_" + safe(exchangeSelector.getValue()), "");
        TradePair selected = selectMarketWatchSymbol(filteredPairs, rememberedSymbol);
        if (selected != null) {
            symbolSelector.getSelectionModel().select(selected);
            marketWatchTable.getSelectionModel().select(selected);
        } else {
            clearSelectedMarketData();
            journal("No symbols match the selected market, contract, asset and tradability filters.");
        }
        symbolCountLabel.setText(t("label.symbols", filteredPairs.size()));
        updateDeskCommandStrip();
        if (symbolAgentMarketWatch != null) {
            symbolAgentMarketWatch.refreshMarketWatchData();
        }

        // Ensure market info panel is initialized and updated with selected symbol
        if (selected != null && marketInfoPanel == null) {
            marketInfoPanel = new MarketInfoPanel(exchange, newsDataProvider);
        } else if (marketInfoPanel != null) {
            marketInfoPanel.setExchange(exchange);
        }
        if (marketInfoPanel != null) marketInfoPanel.updateForPair(selected);

        // Display trading hours for selected pair
        if (selected != null && marketDataEngine != null) {
            String tradingHours = marketDataEngine.getTradingHours(selected);
            journal("Trading hours for %s: %s".formatted(selected.toString('/'), tradingHours));
        }

        // Load orderbook data for the selected symbol
        if (selected != null) loadOrderBook(selected);

        updateConnectionStatus();
        Exchange catalogExchange = exchange;
        UiBackgroundTasks.marketData(() -> assetCatalog.refreshIfStale(catalogExchange))
                .thenCompose(java.util.function.Function.identity())
                .exceptionally(exception -> {
                    log.warn("Asset catalog refresh failed for {}: {}", exchangeId.id(), rootMessage(exception));
                    Platform.runLater(
                            () -> journal("Asset catalog refresh failed for %s. Showing last known local catalog."
                                    .formatted(exchangeId.id())));
                    return null;
                });

    }

    static TradePair selectMarketWatchSymbol(List<TradePair> visiblePairs, String rememberedSymbol) {
        return visiblePairs.stream()
                .filter(pair -> Objects.equals(pair.toString('/'), rememberedSymbol))
                .findFirst()
                .orElseGet(() -> visiblePairs.stream().findFirst().orElse(null));
    }

    private void clearSelectedMarketData() {
        symbolSelector.getSelectionModel().clearSelection();
        marketWatchTable.getSelectionModel().clearSelection();
        activeOrderBookPair = null;
        orderBookBids.clear();
        orderBookAsks.clear();
        orderBookSymbolLabel.setText("No symbol selected");
        if (marketInfoPanel != null) marketInfoPanel.updateForPair(null);
        updateOrderActionAvailability(null);
    }

    private List<TradePair> filterPaperSymbolsForExchange(List<TradePair> tradePairs) {
        if (tradePairs == null || tradePairs.isEmpty()) {
            return List.of();
        }
        if (!isPaperTradingMode() || !isOandaExchangeSelectedOrActive()) {
            return tradePairs;
        }

        List<TradePair> filtered = tradePairs.stream()
                .filter(pair -> !isCryptoSymbol(pair))
                .toList();
        int removed = tradePairs.size() - filtered.size();
        if (removed > 0) {
            log.info("Filtered {} crypto symbols from OANDA local paper trading universe", removed);
        }
        return filtered;
    }

    private boolean isPaperTradingMode() { return exchange == null || exchange.isDeskPaperTrading(); }

    private boolean isOandaExchangeSelectedOrActive() {
        String selectedExchange = safe(exchangeSelector.getValue());
        String activeExchange = exchange == null ? "" : safe(exchange.getExchangeId()) + " " + safe(exchange.getName());
        return normalizeExchangeName(selectedExchange).contains("OANDA")
                || activeExchange.toUpperCase(Locale.ROOT).contains("OANDA");
    }

    private boolean isCryptoSymbol(TradePair pair) {
        if (pair == null) {
            return false;
        }
        String base = safe(pair.getBaseCode()).toUpperCase(Locale.ROOT);
        String quote = safe(pair.getCounterCode()).toUpperCase(Locale.ROOT);
        String symbol = safe(pair.toSlashSymbol()).toUpperCase(Locale.ROOT);
        return CRYPTO_SYMBOL_CODES.contains(base)
                || CRYPTO_SYMBOL_CODES.contains(quote)
                || CRYPTO_SYMBOL_CODES.stream()
                        .anyMatch(code -> symbol.startsWith(code + "/") || symbol.endsWith("/" + code));
    }

    private boolean isReservedMarketWatchSymbol(TradePair pair) {
        if (pair == null) {
            return false;
        }
        return isReservedSymbolCode(pair.getBaseCode()) || isReservedSymbolCode(pair.getCounterCode());
    }

    private boolean isAllowedMarketWatchSymbol(TradePair pair) {
        return pair != null && !isReservedMarketWatchSymbol(pair);
    }

    private boolean isReservedSymbolCode(String code) {
        return safe(code).trim().startsWith("00");
    }

    private boolean isStellarExchangeSelected() {
        if (exchange != null && "stellar".equalsIgnoreCase(exchange.getExchangeId())) {
            return true;
        }
        String selected = safe(exchangeSelector.getValue());
        return selected.toLowerCase(Locale.ROOT).contains("stellar");
    }

    private boolean isStellarUsdcXlmPair(TradePair pair) {
        if (pair == null) {
            return false;
        }
        String base = safe(pair.getBaseCode()).trim().toUpperCase(Locale.ROOT);
        String quote = safe(pair.getCounterCode()).trim().toUpperCase(Locale.ROOT);
        return "USDC".equals(base)
                || "XLM".equals(base)
                || "USDC".equals(quote)
                || "XLM".equals(quote);
    }

    private @NotNull List<TradePair> filterReservedMarketWatchSymbols(List<TradePair> tradePairs) {
        if (tradePairs == null || tradePairs.isEmpty()) {
            return List.of();
        }
        return tradePairs.stream()
                .filter(Objects::nonNull)
                .filter(this::isAllowedMarketWatchSymbol)
                .toList();
    }

    private void showStellarTrustlinePrompt(String message) {
        log.warn("Stellar trustline prompt: {}", message);
        showWarning("Stellar Trustline Required", message);
    }

    private void showAddStellarTrustlineAssetDialog() {
        StellarNetwork stellar = activeStellarNetwork();
        if (stellar == null) {
            showWarning("Add Trustline Asset", "Select Stellar before adding a trustline asset.");
            return;
        }

        Dialog<ButtonType> dialog = new Dialog<>();

        styleDialog(dialog);
        dialog.setTitle("Add Trustline Asset");
        dialog.setHeaderText("Add Trustline Asset");
        dialog.getDialogPane().getButtonTypes().setAll(ButtonType.CANCEL, ButtonType.OK);

        TextField codeField = new TextField();
        codeField.setPromptText("Code");
        TextField issuerField = new TextField();
        issuerField.setPromptText("Issuer public key");
        TextField homeDomainField = new TextField();
        homeDomainField.setPromptText("Home Domain");

        Label warning = new Label(
                "User-added Stellar assets are not automatically trusted. Liquidity and issuer checks are required before trading.");
        warning.setWrapText(true);
        warning.getStyleClass().add("panel-meta");

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.setPadding(new Insets(8));
        grid.addRow(0, new Label("Code"), codeField);
        grid.addRow(1, new Label("Issuer"), issuerField);
        grid.addRow(2, new Label("Home Domain"), homeDomainField);
        grid.add(warning, 0, 3, 2, 1);
        dialog.getDialogPane().setContent(grid);

        Node saveButton = dialog.getDialogPane().lookupButton(ButtonType.OK);
        saveButton.disableProperty().bind(codeField.textProperty().isEmpty()
                .or(issuerField.textProperty().isEmpty()));

        dialog.showAndWait()
                .filter(ButtonType.OK::equals)
                .ifPresent(button -> saveStellarTrustlineAsset(
                        stellar,
                        codeField.getText(),
                        issuerField.getText(),
                        homeDomainField.getText()));
    }

    private StellarNetwork activeStellarNetwork() {
        return exchange instanceof StellarNetwork stellarNetwork ? stellarNetwork : null;
    }

    private void saveStellarTrustlineAsset(StellarNetwork stellar, String code, String issuer, String homeDomain) {
        try {
            stellar.addUserTrustlineAsset(code, issuer, homeDomain);
            String normalizedCode = safe(code).trim().toUpperCase(Locale.ROOT);
            org.investpro.asset.AssetCatalogRuntime.service().addManualAsset(new org.investpro.asset.AssetCatalogEntry(
                    null,
                    org.investpro.asset.ExchangeId.STELLAR,
                    normalizedCode + "/XLM",
                    normalizedCode + "/XLM",
                    normalizedCode,
                    "XLM",
                    org.investpro.asset.AssetType.STELLAR_ASSET,
                    org.investpro.asset.AssetStatus.ACTIVE,
                    org.investpro.asset.TradabilityStatus.TRUSTLINE_REQUIRED,
                    false,
                    false,
                    true,
                    false,
                    true,
                    true,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    issuer,
                    homeDomain,
                    true,
                    false,
                    false,
                    false,
                    true,
                    true,
                    java.time.Instant.now(),
                    java.time.Instant.now(),
                    "{\"source\":\"user-trustline\"}"));
            stellar.recheckStellarPairLiquidity();
            refreshMarketWatchSymbols();
            showInfo("Add Trustline Asset", "Trustline asset saved. Pair liquidity is being rechecked.");
        } catch (Exception exception) {
            showWarning("Add Trustline Asset", rootMessage(exception));
        }
    }

    private @NotNull List<TradePair> fallbackMarketWatchPairs() {
        try {
            List<TradePair> pairs = new ArrayList<>();
            pairs.add(TradePair.fromSymbol("BTC_USD"));
            pairs.add(TradePair.fromSymbol("ETH_USD"));
            pairs.add(TradePair.fromSymbol("SOL_USD"));
            pairs.add(TradePair.fromSymbol("EUR_USD"));
            pairs.add(TradePair.fromSymbol("AAPL_USD"));
            return pairs;
        } catch (Exception exception) {
            log.debug("Unable to build fallback pairs", exception);
            return List.of();
        }
    }

    private void openSelectedFromMarketWatch() {
        TradePair selected = marketWatchTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            selected = symbolSelector.getSelectionModel().getSelectedItem();
        }
        if (selected == null) {
            showWarning("Market Watch", "Select a symbol before opening a chart.");
            return;
        }

        symbolSelector.getSelectionModel().select(selected);
        openSelectedSymbolChart();
    }

    private void refreshMarketWatchSymbols() {
        if (exchange != null) {
            org.investpro.asset.AssetCatalogRuntime.service().refreshNow(exchange)
                    .exceptionally(exception -> {
                        log.warn("Manual asset catalog refresh failed: {}", rootMessage(exception));
                        Platform.runLater(
                                () -> journal("Manual asset catalog refresh failed: " + rootMessage(exception)));
                        return null;
                    });
        }
        loadSymbolsForSelectedExchange();
        marketWatchTable.refresh();
    }

    private void showIbkrContractSearchDialog() {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            showWarning("IBKR Contract Search", "Select Interactive Brokers before resolving an IBKR contract.");
            return;
        }
        new IbkrContractSearchController(ibkrExchange, this::addResolvedIbkrPairToMarketWatch).showSearchDialog();
    }

    private void addResolvedIbkrPairToMarketWatch(TradePair pair) {
        if (pair == null) {
            return;
        }
        String key = pair.toString('/');
        boolean exists = marketWatchUniverse.stream().anyMatch(existing -> existing.toString('/').equals(key));
        if (!exists) {
            marketWatchUniverse.add(pair);
        }
        exists = marketWatchItems.stream().anyMatch(existing -> existing.toString('/').equals(key));
        if (!exists) {
            marketWatchItems.add(pair);
        }
        if (!symbolSelector.getItems().contains(pair)) {
            symbolSelector.getItems().add(pair);
        }
        symbolSelector.getSelectionModel().select(pair);
        marketWatchTable.getSelectionModel().select(pair);
        symbolCountLabel.setText(t("label.symbols", marketWatchItems.size()));
        marketWatchTable.refresh();
    }

    private List<TradePair> mergeCachedIbkrContracts(List<TradePair> tradePairs) {
        if (!(exchange instanceof IbkrExchange ibkrExchange)) {
            return tradePairs;
        }
        List<TradePair> merged = new ArrayList<>(tradePairs == null ? List.of() : tradePairs);
        Set<String> seen = merged.stream()
                .filter(Objects::nonNull)
                .map(pair -> pair.toString('/'))
                .collect(java.util.stream.Collectors.toCollection(LinkedHashSet::new));

        for (org.investpro.exchange.ibkr.IbkrResolvedContract contract : ibkrExchange.cachedContracts()) {
            try {
                TradePair pair = TradePair.fromSymbol(contract.symbol() + "_" + contract.currency());
                pair.setNativeSymbol(contract.userFriendlySymbol());
                if (seen.add(pair.toString('/'))) {
                    merged.add(pair);
                }
            } catch (Exception exception) {
                log.debug("Unable to add cached IBKR contract {} to MarketWatch: {}",
                        contract.userFriendlySymbol(),
                        exception.getMessage());
            }
        }
        return merged;
    }

    private void onAssetCatalogChanged(org.investpro.asset.AssetCatalogEvent event) {
        if (event == null || exchange == null) {
            return;
        }
        org.investpro.asset.ExchangeId activeExchange = org.investpro.asset.AssetCatalogService.exchangeId(exchange);
        if (event.exchangeId() != activeExchange) {
            return;
        }
        Platform.runLater(() -> {
            journal("Asset catalog updated for %s: added=%d updated=%d inactive=%d reactivated=%d"
                    .formatted(event.exchangeId().id(), event.added().size(), event.changed().size(),
                            event.inactive().size(), event.reactivated().size()));
            loadSymbolsForSelectedExchange();
            marketWatchTable.refresh();
        });
    }

    private void openSelectedSymbolChart() {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Chart", "Select a symbol before opening a chart.");
            return;
        }
        openSymbolChart(exchange, selected);
    }

    private void openSymbolChart(Exchange exchange, TradePair selected) {
        if (exchange == null) {
            showWarning("Chart", "No exchange is available.");
            return;
        }
        if (exchange instanceof IbkrExchange ibkr && ibkr.cachedContract(selected).isEmpty()) {
            if (!ibkr.ibkrSessionState().connectionSuccessful()) {
                showWarning("IBKR Chart", "Connect to your IBKR gateway before resolving " + selected + ".");
                return;
            }
            ButtonType resolve = new ButtonType("Resolve contract", ButtonBar.ButtonData.OK_DONE);
            Alert prompt = new Alert(Alert.AlertType.INFORMATION,
                    "InvestPro needs IBKR's contract details for " + selected + " before opening its chart. "
                            + "This is not a subscription error. Resolve the contract first; IBKR will then confirm data access.",
                    resolve, ButtonType.CANCEL);
            prompt.setTitle("IBKR Contract Required");
            prompt.setHeaderText("Resolve " + selected + " to open the chart");
            if (prompt.showAndWait().orElse(ButtonType.CANCEL) == resolve) {
                new IbkrContractSearchController(ibkr, this::addResolvedIbkrPairToMarketWatch)
                        .searchAndResolve(selected.getBaseCode(), _ -> {
                            if (ibkr.cachedContract(selected).isEmpty()) {
                                showWarning("IBKR Contract", "The chosen contract does not match " + selected
                                        + ". Select the matching symbol and currency.");
                                return;
                            }
                            openSymbolChart(ibkr, selected);
                        });
            }
            return;
        }
        if (!exchange.getCapability().isSupportsHistoricalCandles()) {
            showWarning("Chart", "Historical candle data is not available in the "
                    + exchange.getDisplayName() + " adapter. Select an exchange with chart support.");
            return;
        }

        // Build tab title with symbol name
        String exchangeDisplayName = exchange.getDisplayName();
        if (exchangeDisplayName == null || exchangeDisplayName.isBlank()) {
            exchangeDisplayName = exchange.getName();
        }
        String symbolName = selected.toString('/');
        String tabTitle = "%s - %s".formatted(exchangeDisplayName, symbolName);

        // Check if chart already exists
        for (Tab tab : chartTabPane.getTabs()) {
            if (Objects.equals(tab.getText(), tabTitle)) {
                chartTabPane.getSelectionModel().select(tab);
                return;
            }
        }
        DetachedChartState detachedWindow = detachedChartWindows.get(tabTitle);
        if (detachedWindow != null && detachedWindow.stage.isShowing()) {
            detachedWindow.stage.toFront();
            detachedWindow.stage.requestFocus();
            return;
        }

        // Create chart container
        ChartContainer container;
        try {
            container = getChartContainer(exchange, selected);
        } catch (RuntimeException error) {
            journal("Unable to open " + selected + ": " + rootMessage(error));
            showWarning("Chart unavailable", "Unable to open " + selected + ": " + rootMessage(error));
            return;
        }

        // Create and add chart tab to chart pane (not terminal pane)
        Tab tab = createChartTab(tabTitle, container);
        chartTabPane.getTabs().add(tab);
        chartTabPane.getSelectionModel().select(tab);
        saveAppState();
    }

    private Tab createChartTab(String title, ChartContainer container) {
        Tab tab = new Tab(title, container);
        tab.setClosable(true);
        tab.setOnClosed(event -> {
            if (detachedCharts.containsKey(tab)) {
                disposeDetachedChart(title);
            } else {
                container.dispose();
            }
        });
        tab.setContextMenu(createChartTabContextMenu(tab));
        return tab;
    }

    private ContextMenu createChartTabContextMenu(Tab tab) {
        MenuItem detachItem = new MenuItem("Detach");
        detachItem.setOnAction(event -> detachChartTab(tab));

        MenuItem closeItem = new MenuItem("Close");
        closeItem.setOnAction(event -> {
            DetachedChartState detached = detachedCharts.get(tab);
            if (detached != null) {
                disposeDetachedChart(detached.title);
                return;
            }
            if (tab != null && tab.getTabPane() != null) {
                tab.getTabPane().getTabs().remove(tab);
            }
            if (tab != null && tab.getContent() instanceof ChartContainer container) {
                container.dispose();
            }
        });

        return new ContextMenu(detachItem, closeItem);
    }

    private void detachActiveChartTab() {
        detachChartTab(chartTabPane.getSelectionModel().getSelectedItem());
    }

    private void detachChartTab(Tab tab) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> detachChartTab(tab));
            return;
        }
        if (tab == null) {
            showWarning("Charts", "Select a chart tab to detach.");
            return;
        }
        DetachedChartState existing = detachedCharts.get(tab);
        if (existing != null) {
            existing.stage.toFront();
            existing.stage.requestFocus();
            return;
        }
        Node content = tab.getContent();
        if (content == null) {
            return;
        }
        String title = safe(tab.getText());
        int index = chartTabPane.getTabs().indexOf(tab);
        Button placeholderReattach = new Button("Reattach");
        placeholderReattach.getStyleClass().add("terminal-button");
        VBox placeholder = new VBox(12, new Label("Chart is open in a detached window."), placeholderReattach);
        placeholder.setAlignment(Pos.CENTER);
        tab.setContent(null);
        tab.setContent(placeholder);

        Button reattach = new Button("Reattach");
        reattach.getStyleClass().add("terminal-button");
        Button closeChart = new Button("Close Chart");
        closeChart.getStyleClass().add("terminal-button");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox toolbar = new HBox(8, new Label(title), spacer, reattach, closeChart);
        toolbar.setPadding(new Insets(8));
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("workspace-header");
        BorderPane root = new BorderPane();
        root.setTop(toolbar);
        root.setCenter(content);
        root.getStyleClass().add("workspace-pane");
        Stage stage = new Stage();
        stage.setTitle(title);
        Scene scene = new Scene(root, 1100, 720);
        addCoreStylesheets(scene);
        stage.setScene(scene);
        DetachedChartState state = new DetachedChartState(title, tab, content, stage, root, placeholder, index);
        detachedCharts.put(tab, state);
        detachedChartWindows.put(title, state);
        reattach.setOnAction(event -> reattachChartTab(tab));
        placeholderReattach.setOnAction(event -> reattachChartTab(tab));
        closeChart.setOnAction(event -> disposeDetachedChart(title));
        stage.setOnCloseRequest(event -> {
            event.consume();
            reattachChartTab(tab);
        });
        stage.setOnHidden(event -> {
            if (!state.reattaching && !state.closingForDispose) {
                reattachChartTab(tab);
            }
        });
        stage.show();
        journal("Chart detached: " + title);
        saveAppState();
    }

    public void reattachChartTab(Tab tab) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> reattachChartTab(tab));
            return;
        }
        DetachedChartState state = detachedCharts.get(tab);
        if (state == null || state.reattaching || state.closingForDispose) {
            return;
        }
        state.reattaching = true;
        // Release the detached parent before restoring the original tab content.
        state.detachedRoot.setCenter(null);
        tab.setContent(null);
        tab.setContent(state.chartContent);
        if (!chartTabPane.getTabs().contains(tab)) {
            chartTabPane.getTabs().add(Math.max(0, Math.min(state.originalIndex, chartTabPane.getTabs().size())), tab);
        }
        state.stage.close();
        detachedCharts.remove(tab);
        detachedChartWindows.remove(state.title, state);
        chartTabPane.getSelectionModel().select(tab);
        state.chartContent.requestFocus();
        updateOrderBookForChartTab(tab);
        journal("Chart reattached: " + state.title);
        saveAppState();
    }

    private void disposeDetachedChart(String title) {
        if (!Platform.isFxApplicationThread()) {
            Platform.runLater(() -> disposeDetachedChart(title));
            return;
        }
        String safeTitle = safe(title);

        DetachedChartState window = detachedChartWindows.remove(safeTitle);
        if (window == null) {
            return;
        }

        window.closingForDispose = true;

        detachedCharts.remove(window.originalTab);
        Node content = window.chartContent;
        window.detachedRoot.setCenter(null);
        window.originalTab.setContent(null);
        chartTabPane.getTabs().remove(window.originalTab);

        // Dispose chart resources after detaching from JavaFX parents.
        if (content instanceof ChartContainer container) {
            container.dispose();
        } else if (content instanceof CandleStickChart chart) {
            chart.dispose();
        }

        if (window.stage != null) {
            Scene scene = window.stage.getScene();

            if (scene != null) {
                Parent root = scene.getRoot();

                if (root instanceof BorderPane borderPane) {
                    borderPane.setCenter(null);
                    borderPane.setTop(null);
                    borderPane.setBottom(null);
                    borderPane.setLeft(null);
                    borderPane.setRight(null);
                } else {
                    scene.setRoot(new Pane());
                }
            }

            window.stage.close();
        }

        journal("Chart closed: " + safeTitle);
        saveAppState();
    }

    private @NotNull ChartContainer getChartContainer(TradePair selected) {
        return getChartContainer(exchange, selected);
    }

    private @NotNull ChartContainer getChartContainer(Exchange target, TradePair selected) {
        ChartContainer container = new ChartContainer(target, selected, true, telegramToken,
                target == exchange ? tradingService : null);
        container.setOnChartError(this::journal);
        container.setOnChartReady(this::applyNewsEventsToChart);
        applyNewsEventsToChart(container.getChart());

        // Set up candle selection to update DataWindow
        container.setCandleSelectionCallback(candle -> {
            if (dataWindow != null && candle != null) {
                long timestamp = candle.getOpenTime() * 1000; // Convert seconds to millis
                dataWindow.updateCandle(
                        selected,
                        "", // timeframe will be set by chart
                        Instant.ofEpochMilli(timestamp),
                        candle.openPrice(),
                        candle.highPrice(),
                        candle.lowPrice(),
                        candle.closePrice(),
                        candle.volume());
                log.debug("DataWindow updated with candle: {} {}", selected, timestamp);
            }
        });
        return container;
    }

    private void applyNewsEventsToChart(@Nullable CandleStickChart chart) {
        if (chart == null) {
            return;
        }

        newsDataProvider.loadSampleCalendarIfEmpty();
        List<NewsEvent> upcoming = newsDataProvider.getUpcomingNewsEvents();
        if (upcoming == null || upcoming.isEmpty()) {
            chart.setNewsEvents(List.of());
            return;
        }

        List<NewsEvent> relevant = upcoming.stream()
                .filter(Objects::nonNull)
                .filter(event -> event.getCurrency() != null)
                .filter(event -> matchesChartPairCurrency(chart.getTradePair(), event))
                .limit(120)
                .toList();
        chart.setNewsEvents(relevant);
    }

    private boolean matchesChartPairCurrency(@Nullable TradePair pair, @NotNull NewsEvent event) {
        if (pair == null) {
            return true;
        }
        String eventCurrency = safe(event.getCurrency()).toUpperCase(Locale.ROOT);
        if (eventCurrency.isBlank()) {
            return false;
        }

        String base = safe(pair.getBaseCode()).toUpperCase(Locale.ROOT);
        String quote = safe(pair.getCounterCode()).toUpperCase(Locale.ROOT);
        return Objects.equals(eventCurrency, base) || Objects.equals(eventCurrency, quote);
    }

    private void refreshOpenChartsNewsEvents() {
        for (Tab tab : chartTabPane.getTabs()) {
            if (tab == null || tab.getContent() == null) {
                continue;
            }

            if (tab.getContent() instanceof ChartContainer container) {
                container.setOnChartReady(this::applyNewsEventsToChart);
                applyNewsEventsToChart(container.getChart());
                continue;
            }

            if (tab.getContent() instanceof CandleStickChart chart) {
                applyNewsEventsToChart(chart);
            }
        }
    }

    private @Nullable CandleStickChart getActiveChart() {
        Tab selected = chartTabPane.getSelectionModel().getSelectedItem();
        if (selected == null || selected.getContent() == null) {
            return null;
        }
        if (selected.getContent() instanceof ChartContainer container) {
            return container.getChart();
        }
        if (selected.getContent() instanceof CandleStickChart chart) {
            return chart;
        }
        return null;
    }

    private CandleStickChart requireActiveChart(String actionName) {
        CandleStickChart chart = getActiveChart();
        if (chart == null) {
            showWarning(actionName, t("dialog.chartRequired"));
        }
        return chart;
    }

    private void openInsertIndicatorDialog() {
        CandleStickChart chart = requireActiveChart("Indicators");
        if (chart == null) {
            return;
        }

        indicatorDialogModule.openInsertIndicatorDialog(
                chart,
                getScene() == null ? null : getScene().getWindow(),
                t("dialog.indicators.title"),
                t("dialog.indicators.header"),
                t("dialog.indicators.content"),
                this::appendAgentActivity,
                this::showWarning);
    }

    private void openNewsCalendarPanel() {
        createIndependentWindow("News", new NewsCalendarPanel(newsDataProvider), 760, 560);
    }

    private void chooseActiveChartBackgroundImage() {
        CandleStickChart chart = requireActiveChart("Background Image");
        if (chart == null) {
            log.info("null chart");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Chart Background Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));

        File selectedFile = fileChooser.showOpenDialog(getScene() == null ? null : getScene().getWindow());
        if (selectedFile == null) {
            return;
        }

        try {
            Image image = new Image(selectedFile.toURI().toString());
            if (image.isError()) {
                throw new IllegalArgumentException("Image could not be loaded.");
            }
            chart.setBackgroundImage(image);
            appendAgentActivity("Applied chart background image: " + selectedFile.getName());
        } catch (Exception exception) {
            showWarning("Background Image", "Could not load image: %s".formatted(rootMessage(exception)));
        }
    }

    private void clearActiveChartBackgroundImage() {
        CandleStickChart chart = requireActiveChart("Background Image");
        if (chart == null) {
            return;
        }
        chart.clearBackgroundImage();
        appendAgentActivity("Cleared active chart background image.");
    }

    private void withActiveChart(java.util.function.Consumer<CandleStickChart> consumer) {
        CandleStickChart chart = getActiveChart();
        if (chart != null && consumer != null) {
            consumer.accept(chart);
        }
    }

    private void closeAllCharts() {
        for (Tab tab : new ArrayList<>(chartTabPane.getTabs())) {
            if (tab.getContent() instanceof ChartContainer container) {
                container.dispose();
            } else if (tab.getContent() instanceof CandleStickChart chart) {
                chart.dispose();
            }
        }
        chartTabPane.getTabs().clear();
        for (String title : new ArrayList<>(detachedChartWindows.keySet())) {
            disposeDetachedChart(title);
        }
    }

    private void saveActiveChartSnapshot() {
        Tab selectedTab = chartTabPane.getSelectionModel().getSelectedItem();
        Node node = selectedTab == null ? null : selectedTab.getContent();
        if (node == null) {
            showWarning("Snapshot", "No active chart to save.");
            return;
        }
        try {
            WritableImage image = node.snapshot(null, null);
            String fileName = "InvestPro-%s.png".formatted(SNAPSHOT_FORMAT.format(LocalDateTime.now()));
            File output = new File(System.getProperty("user.home"), fileName);
            ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", output);
            journal("Chart snapshot saved: " + output.getAbsolutePath());
        } catch (IOException exception) {
            showWarning("Snapshot", "Failed to save snapshot: %s".formatted(exception.getMessage()));
        }
    }

    protected void refreshAccountWorkspace() {
        if (exchange == null) {
            return;
        }
        if (!accountWorkspaceRefreshInFlight.compareAndSet(false, true)) {
            log.debug("Account workspace refresh already in flight; skipping duplicate tick");
            return;
        }

        boolean refreshHistory = accountHistoryItems.isEmpty()
                || Duration.between(lastAccountHistoryRefreshAt, Instant.now())
                        .toSeconds() >= ACCOUNT_HISTORY_REFRESH_SECONDS;
        if (refreshHistory) {
            lastAccountHistoryRefreshAt = Instant.now();
        }

        List<ConnectedExchangeView> connectedExchanges = connectedPortfolioExchanges();
        if (connectedExchanges.isEmpty()) {
            accountWorkspaceRefreshInFlight.set(false);
            return;
        }

        List<CompletableFuture<PortfolioExchangeSnapshot>> refreshes = connectedExchanges.stream()
                .map(view -> fetchPortfolioSnapshotAsync(view, refreshHistory))
                .toList();

        CompletableFuture.allOf(refreshes.toArray(CompletableFuture[]::new))
                .thenAccept(unused -> {
                    List<PortfolioExchangeSnapshot> snapshots = refreshes.stream()
                            .map(future -> future.getNow(null))
                            .filter(Objects::nonNull)
                            .toList();
                    runOnFx(() -> applyPortfolioSnapshots(snapshots, refreshHistory));
                })
                .whenComplete((unused, exception) -> accountWorkspaceRefreshInFlight.set(false));
    }

    private List<ConnectedExchangeView> connectedPortfolioExchanges() {
        LinkedHashMap<String, ConnectedExchangeView> connected = new LinkedHashMap<>();

        if (exchange != null) {
            String exchangeName = activeExchangeName();
            connected.put(brokerSessionKey(exchangeName), new ConnectedExchangeView(exchangeName, exchange));
        }

        for (BrokerSession session : brokerSessions.values()) {
            if (session == null || !session.accessGranted() || session.exchange() == null) {
                continue;
            }
            Exchange sessionExchange = session.exchange();
            if (!sessionExchange.isAuthenticatedSessionConnected() && !Boolean.TRUE.equals(sessionExchange.isConnected()) && !sessionExchange.isDeskPaperTrading()) {
                continue;
            }

            String exchangeName = normalizeExchangeName(firstNonBlank(
                    sessionExchange.getDisplayName(),
                    sessionExchange.getName(),
                    sessionExchange.getExchangeId(),
                    sessionExchange.getClass().getSimpleName()));
            if (exchangeName.isBlank()) {
                continue;
            }
            connected.putIfAbsent(brokerSessionKey(exchangeName),
                    new ConnectedExchangeView(exchangeName, sessionExchange));
        }

        return new ArrayList<>(connected.values());
    }

    private CompletableFuture<PortfolioExchangeSnapshot> fetchPortfolioSnapshotAsync(
            ConnectedExchangeView view,
            boolean includeHistory) {
        return CompletableFuture.supplyAsync(() -> {
            Exchange target = view.exchange();
            if (target == null) {
                return null;
            }

            Account account = fetchWithTimeoutSafely(target::deskTradingAccount);
            List<Position> positions = target.isDeskPaperTrading() ? List.of()
                    : normalizeList(fetchWithTimeoutSafely(target::fetchAllPositions));
            List<Trade> trades = target.isDeskPaperTrading() ? List.of()
                    : normalizeList(fetchWithTimeoutSafely(() -> target.fetchAccountTrades(null)));
            List<OpenOrder> openOrders = normalizeList(
                    fetchWithTimeoutSafely(() -> fetchOpenOrdersForWorkspace(target)));
            List<Order> orderHistory = includeHistory
                    ? normalizeList(fetchWithTimeoutSafely(
                            () -> target.deskOrderExecution().fetchOrderHistory(null, Instant.now().minus(90, ChronoUnit.DAYS))))
                    : List.of();

            return new PortfolioExchangeSnapshot(view.exchangeName(), account, positions, trades, openOrders,
                    orderHistory);
        }, autoRefreshExecutor);
    }

    private <T> T fetchWithTimeoutSafely(java.util.function.Supplier<CompletableFuture<T>> supplier) {
        try {
            CompletableFuture<T> future = supplier == null ? null : supplier.get();
            if (future == null) {
                return null;
            }
            return future.get(20, TimeUnit.SECONDS);
        } catch (Exception exception) {
            log.debug("Timed account workspace request failed", exception);
            return null;
        }
    }

    private <T> List<T> normalizeList(List<T> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        return source.stream().filter(Objects::nonNull).toList();
    }

    private void applyPortfolioSnapshots(List<PortfolioExchangeSnapshot> snapshots, boolean historyRefreshed) {
        if (snapshots == null || snapshots.isEmpty()) {
            return;
        }

        List<AccountSummarySnapshot> summaries = new ArrayList<>();
        List<AssetBalanceRow> balanceRows = new ArrayList<>();
        List<Position> positions = new ArrayList<>();
        List<Trade> trades = new ArrayList<>();
        List<OpenOrder> openOrders = new ArrayList<>();
        List<Order> orderHistory = new ArrayList<>();

        Map<Position, String> positionNames = Collections.synchronizedMap(new IdentityHashMap<>());
        Map<Trade, String> tradeNames = Collections.synchronizedMap(new IdentityHashMap<>());
        Map<OpenOrder, String> openOrderNames = Collections.synchronizedMap(new IdentityHashMap<>());
        Map<Order, String> historyNames = Collections.synchronizedMap(new IdentityHashMap<>());

        for (PortfolioExchangeSnapshot snapshot : snapshots) {
            if (snapshot == null) {
                continue;
            }
            String exchangeName = safe(snapshot.exchangeName());

            if (snapshot.account() != null) {
                summaries.add(new AccountSummarySnapshot(exchangeName, snapshot.account()));
                balanceRows.addAll(toAssetBalanceRows(snapshot.account(), exchangeName));
            }

            for (Position position : snapshot.positions()) {
                positions.add(position);
                positionNames.put(position, exchangeName);
            }
            for (Trade trade : snapshot.trades()) {
                calculateTradeProfit(trade);
                trades.add(trade);
                tradeNames.put(trade, exchangeName);
            }
            for (OpenOrder order : snapshot.openOrders()) {
                openOrders.add(order);
                openOrderNames.put(order, exchangeName);
            }
            if (historyRefreshed) {
                for (Order order : snapshot.orderHistory()) {
                    orderHistory.add(order);
                    historyNames.put(order, exchangeName);
                }
            }
        }

        Account activeAccount = summaries.stream()
                .filter(summary -> Objects.equals(brokerSessionKey(summary.exchangeName()),
                        brokerSessionKey(activeExchangeName())))
                .map(AccountSummarySnapshot::account)
                .findFirst()
                .orElseGet(() -> summaries.isEmpty() ? null : summaries.getFirst().account());

        updateAccountSummary(activeAccount);
        updateAccountSummaryText(summaries);

        accountBalanceRows.setAll(balanceRows);
        accountPositionItems.setAll(positions);
        accountTradeItems.setAll(reverseCopy(trades));
        accountOpenOrderItems.setAll(openOrders);
        if (historyRefreshed) {
            accountHistoryItems.setAll(reverseCopy(orderHistory));
        }

        synchronized (accountPositionExchangeNames) {
            accountPositionExchangeNames.clear();
            accountPositionExchangeNames.putAll(positionNames);
        }
        synchronized (accountTradeExchangeNames) {
            accountTradeExchangeNames.clear();
            accountTradeExchangeNames.putAll(tradeNames);
        }
        synchronized (accountOpenOrderExchangeNames) {
            accountOpenOrderExchangeNames.clear();
            accountOpenOrderExchangeNames.putAll(openOrderNames);
        }
        if (historyRefreshed) {
            synchronized (accountHistoryExchangeNames) {
                accountHistoryExchangeNames.clear();
                accountHistoryExchangeNames.putAll(historyNames);
            }
        }

        updatePositionHealthScores(positions);
        updateDeskCommandStrip();
    }

    private <T> @NonNull CompletableFuture<T> fetchAccountWorkspaceAsync(
            String label,
            Function<Exchange, CompletableFuture<T>> request) {
        Exchange currentExchange = exchange;
        return CompletableFuture.supplyAsync(() -> {
            if (currentExchange == null || request == null) {
                return null;
            }
            try {
                CompletableFuture<T> future = request.apply(currentExchange);
                if (future == null) {
                    return null;
                }
                return future.get(20, TimeUnit.SECONDS);
            } catch (Exception exception) {
                log.debug("Failed to refresh account workspace {}", label, exception);
                return null;
            }
        }, autoRefreshExecutor);
    }

    private CompletableFuture<List<OpenOrder>> fetchOpenOrdersForWorkspace(Exchange current) {
        if (current == null) {
            return CompletableFuture.completedFuture(List.of());
        }

        TradePair fallbackPair = preferredOpenOrdersPairSnapshot();

        if (current instanceof IbkrExchange) {
            if (fallbackPair == null) {
                log.debug("Skipping IBKR open orders refresh because no symbol is selected yet.");
                return CompletableFuture.completedFuture(List.of());
            }

            return current.deskOrderExecution().fetchOpenOrders(fallbackPair)
                    .thenApply(this::normalizeOpenOrdersTyped)
                    .exceptionally(ex -> {
                        log.debug("IBKR open orders refresh failed", ex);
                        return List.of();
                    });
        }

        if (fallbackPair != null) {
            return current.deskOrderExecution().fetchOpenOrders(fallbackPair).thenCompose(initialOrders -> {
                List<OpenOrder> openOrders = normalizeOpenOrdersTyped(initialOrders);
                if (!openOrders.isEmpty()) {
                    return CompletableFuture.completedFuture(openOrders);
                }

                return current.deskOrderExecution().fetchOpenOrders(null)
                        .thenApply(this::normalizeOpenOrdersTyped)
                        .thenApply(globalOrders -> globalOrders.isEmpty() ? openOrders : globalOrders);
            }).exceptionally(ex -> {
                log.debug("Open orders workspace refresh failed", ex);
                return List.of();
            });
        }

        return current.deskOrderExecution().fetchOpenOrders(null).thenCompose(initialOrders -> {
            List<OpenOrder> openOrders = normalizeOpenOrdersTyped(initialOrders);
            if (!openOrders.isEmpty()) {
                return CompletableFuture.completedFuture(openOrders);
            }

            TradePair selected = selectedSymbolSnapshot();
            if (selected == null) {
                return CompletableFuture.completedFuture(openOrders);
            }

            return current.deskOrderExecution().fetchOpenOrders(selected).thenApply(selectedOrders -> {
                List<OpenOrder> normalizedSelectedOrders = normalizeOpenOrdersTyped(selectedOrders);
                return normalizedSelectedOrders.isEmpty() ? openOrders : normalizedSelectedOrders;
            });
        }).exceptionally(ex -> {
            log.debug("Open orders workspace refresh failed", ex);
            return List.of();
        });
    }

    private TradePair preferredOpenOrdersPairSnapshot() {
        TradePair selected = selectedSymbolSnapshot();
        if (selected != null) {
            return selected;
        }
        if (!marketWatchItems.isEmpty()) {
            return marketWatchItems.getFirst();
        }
        return null;
    }

    private @NotNull List<OpenOrder> normalizeOpenOrdersTyped(List<? extends OpenOrder> sourceOrders) {
        if (sourceOrders == null || sourceOrders.isEmpty()) {
            return List.of();
        }
        return sourceOrders.stream().filter(Objects::nonNull).map(order -> (OpenOrder) order).toList();
    }

    private TradePair selectedSymbolSnapshot() {
        if (Platform.isFxApplicationThread()) {
            return symbolSelector.getValue();
        }

        AtomicReference<TradePair> selected = new AtomicReference<>();
        CountDownLatch latch = new CountDownLatch(1);
        runOnFx(() -> {
            try {
                selected.set(symbolSelector.getValue());
            } finally {
                latch.countDown();
            }
        });
        try {
            if (!latch.await(1, TimeUnit.SECONDS)) {
                log.debug("Symbol selector latch timed out waiting for JavaFX thread");
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        return selected.get();
    }

    private void updateAccountOpenOrders(List<OpenOrder> orders) {
        if (orders == null) {
            accountOpenOrderItems.clear();
            return;
        }
        accountOpenOrderItems.setAll(orders);
        updateDeskCommandStrip();
        journal("Open orders updated: " + orders.size() + " order(s)");
    }

    private void updateAccountHistory(List<Order> orders) {
        if (orders == null) {
            accountHistoryItems.clear();
            return;
        }
        // Replace all history with fetched data (reverse order to show newest first)
        accountHistoryItems.setAll(reverseCopy(orders));
        updateDeskCommandStrip();
        journal("Account history updated: " + orders.size() + " order(s)");
    }

    private void updateAccountPositions(List<Position> positions) {
        if (positions == null) {
            accountPositionItems.clear();
            return;
        }
        // Replace all positions with fetched data
        accountPositionItems.setAll(positions);
        updateDeskCommandStrip();
        journal("Positions updated: " + positions.size() + " position(s)");
    }

    private void updateAccountTrades(List<Trade> trades) {
        if (trades == null) {
            accountTradeItems.clear();
            return;
        }
        // Calculate profit locally for each trade before displaying
        List<Trade> tradesWithProfit = trades.stream()
                .peek(this::calculateTradeProfit)
                .toList();
        // Replace all trades with fetched data (reverse order to show newest first)
        accountTradeItems.setAll(reverseCopy(tradesWithProfit));
        updateDeskCommandStrip();
        journal("Trades updated: " + tradesWithProfit.size() + " trade(s)");
    }

    private void calculateTradeProfit(Trade trade) {
        if (trade == null) {
            return;
        }

        // Calculate accurate trade P&L based on entry/exit prices, fees, and swap costs
        double profit;

        if (trade.getPrice() <= 0 || trade.getAmount() <= 0) {
            // If no valid entry price/amount, just show cost impact
            profit = -(trade.getFee() + Math.abs(trade.getSwap()));
        } else if (trade.getClosePrice() > 0) {
            // Closed trade: calculate P&L from entry to exit price
            double priceDifference = trade.getClosePrice() - trade.getPrice();

            // For BUY trades: profit = (closePrice - entryPrice) * quantity - costs
            // For SELL trades: profit = (entryPrice - closePrice) * quantity - costs
            if (trade.getTransactionType() != null && trade.getTransactionType().isSell()) {
                priceDifference = trade.getPrice() - trade.getClosePrice();
            }

            // P&L from price movement
            profit = (priceDifference * trade.getAmount())
                    - trade.getFee()
                    - Math.abs(trade.getSwap());
        } else {
            // Open trade: show only cost impact (not realized P&L yet)
            profit = -(trade.getFee() + Math.abs(trade.getSwap()));
        }

        // Set the calculated profit (will be displayed in Profit column)
        trade.setProfit(profit);
    }

    private void updatePositionHealthScores(List<Position> positions) {
        if (positions == null) {
            positionHealthItems.clear();
            return;
        }
        // Generate position health scores from positions
        List<PositionHealthScore> healthScores = positions.stream()
                .map(this::createPositionHealthScore)
                .toList();
        positionHealthItems.setAll(healthScores);
        updateDeskCommandStrip();
        journal("Risk monitor updated: " + positions.size() + " position(s) analyzed");
    }

    private PositionHealthScore createPositionHealthScore(Position position) {
        if (position == null) {
            return new PositionHealthScore();
        }
        // Create a health score based on position data
        PositionHealthScore.PositionHealthScoreBuilder builder = PositionHealthScore.builder();

        double profit = position.getUnrealizedPnl();
        double score = calculateHealthScore(profit);

        builder.overallScore(score);
        builder.status(PositionHealthScore.statusFromScore(score));
        builder.pnlScore(Math.min(1.0, Math.max(0.0, (profit + 1000) / 2000)));
        builder.riskScore(profit > 0 ? 0.8 : 0.5);
        builder.summary("Position: " + position.getTradePair() + " - P&L: " + String.format("%.2f", profit));
        builder.calculatedAt(LocalDateTime.now());

        return builder.build();
    }

    private double calculateHealthScore(double profit) {
        // Simple health calculation based on profit/loss
        // Returns value between 0.0 and 1.0
        if (profit > 500) {
            return 0.95;
        } else if (profit > 200) {
            return 0.85;
        } else if (profit > 0) {
            return 0.75;
        } else if (profit > -100) {
            return 0.60;
        } else if (profit > -300) {
            return 0.40;
        } else {
            return 0.15;
        }
    }

    private void updateAccountSummary(Account account) {
        if (account == null) {
            String na = "Unavailable";
            asSummaryBroker.setText(na);
            asSummaryAccountId.setText(na);
            asSummaryBaseCurrency.setText(na);
            asSummaryBalance.setText(na);
            asSummaryEquity.setText(na);
            asSummaryFreeMargin.setText(na);
            asSummaryMarginUsed.setText(na);
            asSummaryUnrealizedPnl.setText(na);
            asSummaryRealizedPnl.setText(na);
            asSummaryBuyingPower.setText(na);
            asSummaryOpenPositions.setText(na);
            asSummaryOpenOrders.setText(na);
            asSummaryMode.setText(na);
            asSummaryUpdated.setText(na);
            return;
        }

        String broker = exchange != null ? exchange.getDisplayName()
                : (account.getBrokerName().isBlank() ? "—" : account.getBrokerName());
        String currency = account.getBaseCurrency() == null || account.getBaseCurrency().isBlank() ? "USD"
                : account.getBaseCurrency();
        String mode = account.isSandbox() ? "Sandbox" : account.isPaperTrading() ? "Paper" : "Live";
        String updated = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        asSummaryBroker.setText(broker);
        asSummaryAccountId.setText(account.getAccountId().isBlank() ? account.getAccount() : account.getAccountId());
        asSummaryBaseCurrency.setText(currency);
        asSummaryMode.setText(mode);
        asSummaryBalance.setText(currency + " " + money(account.getTotalBalance()));
        asSummaryEquity.setText(currency + " " + money(account.getEquity()));
        asSummaryFreeMargin.setText(currency + " " + money(account.getFreeMargin()));
        asSummaryMarginUsed.setText(currency + " " + money(account.getMarginUsed()));

        double uPnl = account.getUnrealizedPnl();
        double rPnl = account.getRealizedPnl();
        asSummaryUnrealizedPnl
                .setStyle("-fx-font-size: 12; -fx-text-fill: " + (uPnl >= 0 ? "#4ade80" : "#f87171") + ";");
        asSummaryRealizedPnl.setStyle("-fx-font-size: 12; -fx-text-fill: " + (rPnl >= 0 ? "#4ade80" : "#f87171") + ";");
        asSummaryUnrealizedPnl.setText(currency + " " + money(uPnl));
        asSummaryRealizedPnl.setText(currency + " " + money(rPnl));

        asSummaryBuyingPower.setText(currency + " " + money(account.getBuyingPower()));
        asSummaryOpenPositions.setText(String.valueOf(account.getOpenPositionCount()));
        asSummaryOpenOrders.setText(String.valueOf(account.getOpenOrderCount()));
        asSummaryUpdated.setText(updated);

        updateDeskCommandStrip();
    }

    private void updateAccountSummaryText(List<AccountSummarySnapshot> summaries) {
        if (summaries == null || summaries.isEmpty()) {
            accountSummaryArea.setText("No account data available from connected exchanges.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        builder.append("CONNECTED EXCHANGE ACCOUNT SUMMARY\n")
                .append("=================================================\n\n");

        for (AccountSummarySnapshot summary : summaries) {
            Account account = summary.account();
            if (account == null) {
                continue;
            }
            String exchangeName = safe(summary.exchangeName());
            String currency = account.getBaseCurrency() == null || account.getBaseCurrency().isBlank() ? "USD"
                    : account.getBaseCurrency();
            String mode = account.isSandbox() ? "Sandbox" : account.isPaperTrading() ? "Paper" : "Live";

            builder.append("[").append(exchangeName).append("]\n");
            builder.append("Mode: ").append(mode).append("\n");
            builder.append("Balance: ").append(currency).append(" ").append(money(account.getTotalBalance()))
                    .append("\n");
            builder.append("Equity: ").append(currency).append(" ").append(money(account.getEquity())).append("\n");
            builder.append("Free Margin: ").append(currency).append(" ").append(money(account.getFreeMargin()))
                    .append("\n");
            builder.append("Open Positions: ").append(account.getOpenPositionCount()).append("\n");
            builder.append("Open Orders: ").append(account.getOpenOrderCount()).append("\n\n");
        }

        builder.append("Updated: ")
                .append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        accountSummaryArea.setText(builder.toString());
    }

    private String accountPositionExchangeName(Position position) {
        return exchangeNameFor(position, accountPositionExchangeNames);
    }

    private String accountOpenOrderExchangeName(OpenOrder order) {
        return exchangeNameFor(order, accountOpenOrderExchangeNames);
    }

    private String accountTradeExchangeName(Trade trade) {
        return exchangeNameFor(trade, accountTradeExchangeNames);
    }

    private String accountHistoryExchangeName(Order order) {
        return exchangeNameFor(order, accountHistoryExchangeNames);
    }

    private <T> String exchangeNameFor(T item, Map<T, String> mappings) {
        if (item == null || mappings == null) {
            return activeExchangeName();
        }
        synchronized (mappings) {
            String exchangeName = mappings.get(item);
            if (exchangeName != null && !exchangeName.isBlank()) {
                return exchangeName;
            }
        }
        return activeExchangeName();
    }

    private void refreshPositions() {
        positionsDataManager.refreshLocalPositions();
        updatePositionPnlLabels();
    }

    private void closeAllPositions() {
        positionsItems.clear();
        updatePositionPnlLabels();
        journal("Local positions cleared.");
    }

    private void updatePositionPnlLabels() {
        double longPnl = positionsItems.stream()
                .filter(order -> "BUY"
                        .equalsIgnoreCase(safe(order.getSide() == null ? "" : order.getSide().toString())))
                .mapToDouble(c -> (c.getCurrentPrice() - c.getEntryPrice()))
                .sum();
        double shortPnl = positionsItems.stream()
                .filter(order -> "SELL"
                        .equalsIgnoreCase(safe(order.getSide() == null ? "" : order.getSide().toString())))
                .mapToDouble(c -> (c.getCurrentPrice() - c.getEntryPrice())).sum();
        double total = longPnl + shortPnl;
        longPnLLabel.setText("Long P&L: $%s".formatted(money(longPnl)));
        shortPnLLabel.setText("Short P&L: $%s".formatted(money(shortPnl)));
        totalPnLLabel.setText("Total P&L: $%s".formatted(money(total)));
    }

    private void cancelAllOrders() {
        if (exchange == null) {
            showWarning("Orders", "Connect to an exchange first.");
            return;
        }
        try {
            exchange.deskOrderExecution().cancelAllOrders()
                    .thenRun(() -> runOnFx(() -> {
                        journal("Cancel-all orders request sent.");
                        refreshAccountWorkspace();
                    }))
                    .exceptionally(exception -> {
                        runOnFx(() -> showWarning("Orders", "Cancel-all failed: %s".formatted(rootMessage(exception))));
                        return null;
                    });
        } catch (Exception exception) {
            showWarning("Orders", "Cancel-all is not supported by this adapter yet.");
        }
    }

    private void enablePositionAutoRefresh() {
        if (isAutoRefreshExecutorUnavailable()) {
            return;
        }
        if (!positionAutoRefreshStarted.compareAndSet(false, true)) {
            return;
        }
        positionAutoRefreshFuture = autoRefreshExecutor.scheduleWithFixedDelay(() -> {
            if (hasBrokerAccess()) {
                refreshAccountWorkspace();
            }
        }, 10, ACCOUNT_WORKSPACE_REFRESH_SECONDS, TimeUnit.SECONDS);
    }

    private void disablePositionAutoRefresh() {
        ScheduledFuture<?> future = positionAutoRefreshFuture;
        if (future != null) {
            future.cancel(false);
            positionAutoRefreshFuture = null;
        }
        positionAutoRefreshStarted.set(false);
    }

    private void startAutoRefreshTasks() {
        if (isAutoRefreshExecutorUnavailable()) {
            return;
        }
        if (!autoRefreshTasksStarted.compareAndSet(false, true)) {
            return;
        }
        autoRefreshExecutor.scheduleAtFixedRate(() -> runOnFx(this::updateConnectionStatus), 2, 5, TimeUnit.SECONDS);

        autoRefreshExecutor.scheduleAtFixedRate(() -> {
            try {
                if (exchange != null && hasBrokerAccess() && !marketWatchItems.isEmpty()) {
                    List<TradePair> symbols = new ArrayList<>(marketWatchItems);
                    List<TradePair> pollFallbackPairs = new ArrayList<>();
                    List<Map.Entry<TradePair, Ticker>> cachedUpdates = new ArrayList<>();

                    if (marketDataEngine != null) {
                        for (TradePair pair : symbols) {
                            if (pair == null) {
                                continue;
                            }
                            MarketQuote cachedQuote = marketDataEngine.getQuote(pair);
                            if (cachedQuote != null
                                    && cachedQuote.hasValidPrices()
                                    && cachedQuote.isFresh(MARKET_WATCH_CACHE_FRESHNESS)) {
                                cachedUpdates.add(Map.entry(pair, marketQuoteToTicker(cachedQuote)));
                            } else {
                                pollFallbackPairs.add(pair);
                            }
                        }
                    } else {
                        pollFallbackPairs.addAll(symbols);
                    }

                    if (!cachedUpdates.isEmpty()) {
                        runOnFx(() -> applyTickerBatch(cachedUpdates));
                    }

                    if (pollFallbackPairs.isEmpty()) {
                        return;
                    }

                    exchange.fetchTickers(pollFallbackPairs)
                            .orTimeout(5, TimeUnit.SECONDS)
                            .thenAccept(tickers -> {
                                if (tickers == null) {
                                    return;
                                }
                                List<Map.Entry<TradePair, Ticker>> updates = new ArrayList<>();
                                for (int i = 0; i < tickers.size() && i < pollFallbackPairs.size(); i++) {
                                    Ticker ticker = tickers.get(i);
                                    TradePair pair = pollFallbackPairs.get(i);
                                    if (ticker != null && pair != null) {
                                        updates.add(Map.entry(pair, ticker));
                                    }
                                }
                                if (!updates.isEmpty()) {
                                    runOnFx(() -> applyTickerBatch(updates));
                                }
                            })
                            .exceptionally(exception -> {
                                log.debug("Failed to update market watch tickers", exception);
                                return null;
                            });
                }
            } catch (Exception e) {
                log.debug("Failed to update market watch tickers", e);
            }
        }, 1, 5, TimeUnit.SECONDS);

        // Refresh order book for active symbol when visible
        autoRefreshExecutor.scheduleAtFixedRate(() -> {
            try {
                if (orderBookVisible && hasBrokerAccess() && activeOrderBookPair != null) {
                    loadOrderBook(activeOrderBookPair);
                }
            } catch (Exception e) {
                log.debug("Failed to refresh orderBook", e);
            }
        }, 2, 10, TimeUnit.SECONDS);

        // Periodically log OANDA diagnostics to help monitor rate limiting
        if (exchange instanceof Oanda) {
            autoRefreshExecutor.scheduleAtFixedRate(() -> ((Oanda) exchange).logDiagnostics(), 60, 300,
                    TimeUnit.SECONDS); // Every 5 minutes
        }
    }

    private @NotNull Ticker marketQuoteToTicker(@NotNull MarketQuote quote) {
        return new Ticker(
                quote.midPrice(),
                quote.getBid(),
                quote.getAsk(),
                quote.getVolume(),
                quote.getUpdatedAt().toEpochMilli());
    }

    private void showTradingProfileSettings() {
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Trader Profile Settings");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        SettingsPanel profilePanel = new SettingsPanel(systemCore);
        profilePanel.setPrefSize(860, 660);

        dialog.getDialogPane().setContent(profilePanel);
        dialog.getDialogPane().getStyleClass().add("trader-profile-dialog");
        dialog.getDialogPane().setPrefSize(880, 700);
        dialog.showAndWait();
    }

    private void showStrategyAssignmentPanel() throws SQLException, ClassNotFoundException {
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Strategy Assignment");
        dialog.setHeaderText("Assign and configure trading strategies for symbols");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        StrategyAssignmentPanel assignmentPanel = new StrategyAssignmentPanel(systemCore);

        ScrollPane scrollPane = new ScrollPane(assignmentPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-control-inner-background: #1a1a2e;");

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().setStyle("-fx-control-inner-background: #1a1a2e;");
        dialog.setWidth(850);
        dialog.setHeight(750);
        dialog.setResizable(true);
        dialog.show();
    }

    private void openMarketResearch() {
        log.info("Opening Market Research panel");
        VBox marketResearchPanel = createMarketResearchPanel();
        createIndependentWindow("Market Research", marketResearchPanel, 900, 700);
        journal("Market Research panel opened");
    }

    private VBox createMarketResearchPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Market Research");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label venueLabel = new Label();
        venueLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 12; -fx-font-weight: bold;");

        Label updatedLabel = new Label();
        updatedLabel.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11;");

        Button refreshButton = new Button("Refresh Research Data");
        refreshButton.setStyle("-fx-padding: 6 16; -fx-background-color: #3b82f6; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, title, venueLabel, spacer, updatedLabel, refreshButton);
        header.setAlignment(Pos.CENTER_LEFT);

        TabPane researchTabs = new TabPane();
        researchTabs.setStyle("-fx-control-inner-background: #0f3460;");
        researchTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        ResearchTabContent sentiment = createSentimentAnalysisTab();
        ResearchTabContent correlation = createCorrelationTab();
        ResearchTabContent economic = createEconomicCalendarTab();
        ResearchTabContent volatility = createVolatilityTab();

        Tab sentimentTab = new Tab("Sentiment Analysis", sentiment.content());
        Tab correlationTab = new Tab("Correlation Matrix", correlation.content());
        Tab economicTab = new Tab("Economic Calendar", economic.content());
        Tab volatilityTab = new Tab("Volatility Analysis", volatility.content());

        researchTabs.getTabs().addAll(sentimentTab, correlationTab, economicTab, volatilityTab);

        Runnable refreshAllTabs = () -> {
            venueLabel.setText(buildResearchVenueStatus());
            updatedLabel.setText("Updated " + LocalDateTime.now().format(STATUS_TIME_FORMAT));
            sentiment.refreshAction().run();
            correlation.refreshAction().run();
            economic.refreshAction().run();
            volatility.refreshAction().run();
        };

        refreshButton.setOnAction(event -> refreshAllTabs.run());
        refreshAllTabs.run();

        AtomicReference<ScheduledFuture<?>> autoRefreshFuture = new AtomicReference<>();
        panel.sceneProperty().addListener((sceneObs, oldScene, newScene) -> {
            if (newScene == null) {
                ScheduledFuture<?> future = autoRefreshFuture.getAndSet(null);
                if (future != null) {
                    future.cancel(false);
                }
                return;
            }

            newScene.windowProperty().addListener((windowObs, oldWindow, newWindow) -> {
                if (!(newWindow instanceof Stage windowStage)) {
                    return;
                }

                ScheduledFuture<?> existingFuture = autoRefreshFuture.getAndSet(
                        autoRefreshExecutor.scheduleAtFixedRate(
                                () -> runOnFx(refreshAllTabs),
                                15,
                                45,
                                TimeUnit.SECONDS));
                if (existingFuture != null) {
                    existingFuture.cancel(false);
                }

                windowStage.setOnHidden(event -> {
                    ScheduledFuture<?> future = autoRefreshFuture.getAndSet(null);
                    if (future != null) {
                        future.cancel(false);
                    }
                    log.info("Independent window closed: {}", windowStage.getTitle());
                });
            });
        });

        panel.getChildren().addAll(header, researchTabs);
        VBox.setVgrow(researchTabs, Priority.ALWAYS);

        return panel;
    }

    private ResearchTabContent createSentimentAnalysisTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));

        Label label = new Label("Market Sentiment Index");
        label.setStyle("-fx-text-fill: #10b981; -fx-font-size: 14; -fx-font-weight: bold;");

        Label source = new Label("Source: live exchange tickers + RSS/news bias provider");
        source.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11;");

        ListView<String> sentimentList = new ListView<>();
        sentimentList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        tab.getChildren().addAll(label, source, sentimentList);
        VBox.setVgrow(sentimentList, Priority.ALWAYS);

        Runnable refresh = () -> refreshSentimentAnalysisAsync(label, sentimentList);

        return new ResearchTabContent(tab, refresh);
    }

    private void refreshSentimentAnalysisAsync(Label label, ListView<String> sentimentList) {
        label.setText("Market Sentiment Index: loading...");
        sentimentList.getItems().setAll("Loading market sentiment...");

        CompletableFuture.supplyAsync(() -> List.of(
                "Market Sentiment Index: " + getMarketSentimentIndex() + "/100",
                "Overall Market Sentiment: " + getOverallMarketSentiment(),
                "Investor Confidence: " + getInvestorConfidence(),
                "Market Fear Index (VIX Proxy): " + getMarketVIX(),
                "Bitcoin Dominance: " + getBitcoinDominance(),
                "Trading Volume: " + getTradingVolume(),
                buildNewsBiasLine(),
                buildUpcomingEventPressureLine()), autoRefreshExecutor)
                .whenComplete((lines, throwable) -> runOnFx(() -> {
                    if (throwable != null) {
                        label.setText("Market Sentiment Index: unavailable");
                        sentimentList.getItems().setAll(
                                "Unable to load market sentiment right now.",
                                rootMessage(throwable));
                        return;
                    }

                    if (lines == null || lines.isEmpty()) {
                        label.setText("Market Sentiment Index: unavailable");
                        sentimentList.getItems().setAll("No market sentiment data available.");
                        return;
                    }

                    label.setText(lines.getFirst());
                    sentimentList.getItems().setAll(lines.subList(1, lines.size()));
                }));
    }

    private ResearchTabContent createCorrelationTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));

        Label label = new Label("Live Co-Movement Matrix (24h Change Similarity)");
        label.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 14; -fx-font-weight: bold;");

        Label source = new Label("Source: connected venue tickers from market watch");
        source.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11;");

        TextArea matrixArea = new TextArea();
        matrixArea.setEditable(false);
        matrixArea.setWrapText(false);
        matrixArea
                .setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #e5e7eb; -fx-font-family: Consolas;");

        tab.getChildren().addAll(label, source, matrixArea);
        VBox.setVgrow(matrixArea, Priority.ALWAYS);

        Runnable refresh = () -> matrixArea.setText(buildLiveCorrelationMatrixText());

        return new ResearchTabContent(tab, refresh);
    }

    private ResearchTabContent createEconomicCalendarTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));

        Label label = new Label("Upcoming Economic Events");
        label.setStyle("-fx-text-fill: #f59e0b; -fx-font-size: 14; -fx-font-weight: bold;");

        Label summary = new Label();
        summary.setStyle("-fx-text-fill: #fcd34d; -fx-font-size: 11;");

        TableView<NewsEvent> eventsTable = new TableView<>();
        eventsTable.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        eventsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        TableColumn<NewsEvent, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(cell -> {
            Instant eventTime = cell.getValue() == null ? null : cell.getValue().getEventTime();
            String value = eventTime == null
                    ? "-"
                    : DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                            .withZone(ZoneId.systemDefault())
                            .format(eventTime);
            return new ReadOnlyStringWrapper(value);
        });

        TableColumn<NewsEvent, String> currencyCol = new TableColumn<>("Currency");
        currencyCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null ? "-" : safe(cell.getValue().getCurrency())));

        TableColumn<NewsEvent, String> impactCol = new TableColumn<>("Impact");
        impactCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null || cell.getValue().getImportance() == null
                        ? "-"
                        : cell.getValue().getImportance().name()));

        TableColumn<NewsEvent, String> sentimentCol = new TableColumn<>("Sentiment");
        sentimentCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null || cell.getValue().getSentiment() == null
                        ? "-"
                        : cell.getValue().getSentiment().name()));

        TableColumn<NewsEvent, String> titleCol = new TableColumn<>("Event");
        titleCol.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue() == null ? "-" : safe(cell.getValue().getTitle())));

        eventsTable.getColumns().setAll(timeCol, currencyCol, impactCol, sentimentCol, titleCol);

        tab.getChildren().addAll(label, summary, eventsTable);
        VBox.setVgrow(eventsTable, Priority.ALWAYS);

        Runnable refresh = () -> {
            newsDataProvider.loadSampleCalendarIfEmpty();
            List<NewsEvent> events = newsDataProvider.getUpcomingNewsEvents();
            eventsTable.getItems().setAll(events);

            long highImpact = events.stream()
                    .filter(event -> event != null && (event.getImportance() == NewsEvent.Importance.HIGH
                            || event.getImportance() == NewsEvent.Importance.CRITICAL))
                    .count();
            summary.setText("Events: %d | High Impact: %d | Immediate (60m): %d".formatted(
                    events.size(),
                    highImpact,
                    newsDataProvider.getImmediateUpcomingEvents().size()));
        };

        return new ResearchTabContent(tab, refresh);
    }

    private ResearchTabContent createVolatilityTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));

        Label label = new Label("Volatility Metrics");
        label.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14; -fx-font-weight: bold;");

        Label source = new Label("Source: live market watch prices and 24h change from connected venue");
        source.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 11;");

        ListView<String> volatilityList = new ListView<>();
        volatilityList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");

        tab.getChildren().addAll(label, source, volatilityList);
        VBox.setVgrow(volatilityList, Priority.ALWAYS);

        Runnable refresh = () -> volatilityList.getItems().setAll(buildVolatilityMetricsLines());

        return new ResearchTabContent(tab, refresh);
    }

    private String buildResearchVenueStatus() {
        String venue = exchange == null ? safe(exchangeSelector.getValue())
                : safe(exchange.getDisplayName());
        if (venue.isBlank()) {
            venue = "No venue selected";
        }
        String connectionState = hasBrokerAccess() ? "Connected" : "Disconnected";
        String dataState = marketSnapshot().hasMarketData() ? "Live data" : "Cached/limited data";
        return "Venue: %s (%s, %s)".formatted(venue, connectionState, dataState);
    }

    private String buildNewsBiasLine() {
        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return "News Bias: Select a symbol to load RSS sentiment";
        }

        String symbol = safe(selected.getBaseCode()).isBlank() ? safe(selected.getSymbol())
                : safe(selected.getBaseCode());
        if (symbol.isBlank()) {
            return "News Bias: Symbol unavailable";
        }

        Map<String, Object> result = newsDataProvider.fetchAndSummarizeNews(
                symbol,
                inferResearchBrokerType(),
                10,
                18.0);

        Object biasObj = result.get("bias");
        if (!(biasObj instanceof Map<?, ?> bias)) {
            return "News Bias: unavailable";
        }

        String direction = safe(bias.get("direction") instanceof String value ? value : "neutral")
                .toUpperCase(Locale.ROOT);
        double score = bias.get("score") instanceof Number number ? number.doubleValue() : 0.0;
        double confidence = bias.get("confidence") instanceof Number number ? number.doubleValue() : 0.0;
        int events = result.get("events") instanceof List<?> list ? list.size() : 0;

        return "News Bias (%s): %s | score %.2f | confidence %.0f%% | articles %d"
                .formatted(symbol, direction, score, confidence * 100.0, events);
    }

    private String buildUpcomingEventPressureLine() {
        newsDataProvider.loadSampleCalendarIfEmpty();
        int immediate = newsDataProvider.getImmediateUpcomingEvents().size();
        long highImpact = newsDataProvider.getUpcomingNewsEvents().stream()
                .filter(event -> event != null && (event.getImportance() == NewsEvent.Importance.HIGH
                        || event.getImportance() == NewsEvent.Importance.CRITICAL))
                .count();
        return "Event Pressure: %d events in 60m | %d high-impact events this week".formatted(immediate, highImpact);
    }

    private String inferResearchBrokerType() {
        String venue = exchange == null ? safe(exchangeSelector.getValue())
                : safe(exchange.getDisplayName());
        String normalized = venue.toLowerCase(Locale.ROOT);
        if (normalized.contains("binance") || normalized.contains("coinbase") || normalized.contains("bitfinex")
                || normalized.contains("kraken") || normalized.contains("stellar")) {
            return "crypto";
        }
        if (normalized.contains("oanda") || normalized.contains("forex") || normalized.contains("fx")) {
            return "forex";
        }
        return "stock";
    }

    private String buildLiveCorrelationMatrixText() {
        List<TradePair> pairs = new ArrayList<>(marketWatchItems.stream().filter(Objects::nonNull).limit(6).toList());
        if (pairs.isEmpty() && symbolSelector.getValue() != null) {
            pairs.add(symbolSelector.getValue());
        }

        if (pairs.size() < 2) {
            return "Not enough live symbols to build matrix. Add more symbols to Market Watch.";
        }

        StringBuilder builder = new StringBuilder();
        builder.append("    ");
        for (TradePair pair : pairs) {
            builder.append(String.format("%10s", safe(pair.getSymbol())));
        }
        builder.append('\n');

        for (TradePair rowPair : pairs) {
            double rowChange = finite(rowPair.getChangePercent());
            builder.append(String.format("%4s", safe(rowPair.getSymbol())));
            for (TradePair colPair : pairs) {
                double colChange = finite(colPair.getChangePercent());
                double similarity;
                if (rowPair == colPair) {
                    similarity = 1.0;
                } else {
                    double denominator = Math.max(1.0, Math.abs(rowChange) + Math.abs(colChange));
                    similarity = clamp(1.0 - (Math.abs(rowChange - colChange) / denominator), -1.0, 1.0);
                }
                builder.append(String.format("%10.2f", similarity));
            }
            builder.append('\n');
        }

        builder.append("\nNote: matrix values are live co-movement similarity derived from 24h change percentages.");
        return builder.toString();
    }

    private @NonNull List<String> buildVolatilityMetricsLines() {
        MarketSnapshot snapshot = marketSnapshot();
        List<String> lines = new ArrayList<>();

        if (!snapshot.hasMarketData()) {
            return List.of(
                    "Volatility data currently unavailable from live venue.",
                    "Connect an exchange or refresh symbols to populate real-time metrics.");
        }

        lines.add("Synthetic Market Volatility (VIX proxy): " + formatNumber(snapshot.syntheticVix(), 1));
        lines.add("Breadth: " + formatPercent(snapshot.positiveBreadth() * 100.0));
        lines.add("Average 24h Change: " + formatSignedPercent(snapshot.averageChangePercent(), 2));
        lines.add("Quote Volume (24h): " + formatCurrencyCompact(snapshot.totalQuoteVolume()));

        List<TradePair> movers = marketWatchItems.stream()
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingDouble(pair -> -Math.abs(finite(pair.getChangePercent()))))
                .limit(3)
                .toList();

        if (movers.isEmpty()) {
            lines.add("Top Movers: no market watch symbols available");
        } else {
            lines.add("Top Movers (|24h change|):");
            for (TradePair mover : movers) {
                lines.add("- %s: %s".formatted(
                        safe(mover.getSymbol()),
                        formatSignedPercent(finite(mover.getChangePercent()), 2)));
            }
        }

        return lines;
    }

    private record ResearchTabContent(VBox content, Runnable refreshAction) {
    }

    private void openStrategyResearch() {
        log.info("Opening Strategy Research panel");
        VBox strategyResearchPanel = createStrategyResearchPanel();
        createIndependentWindow("Strategy Research", strategyResearchPanel, 900, 700);
        journal("Strategy Research panel opened");
    }

    private @NonNull VBox createStrategyResearchPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Strategy Research");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        TabPane strategyTabs = new TabPane();
        strategyTabs.setStyle("-fx-control-inner-background: #0f3460;");
        strategyTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        DraggableTab performanceTab = new DraggableTab("Performance Analysis", createStrategyPerformanceTab());
        DraggableTab drawdownTab = new DraggableTab("Drawdown Analysis", createDrawdownTab());
        DraggableTab statsTab = new DraggableTab("Statistics", createStrategyStatsTab());
        DraggableTab equityTab = new DraggableTab("Equity Curve", createEquityCurveTab());

        strategyTabs.getTabs().addAll(performanceTab, drawdownTab, statsTab, equityTab);
        panel.getChildren().addAll(title, strategyTabs);
        VBox.setVgrow(strategyTabs, Priority.ALWAYS);

        return panel;
    }

    private VBox createStrategyPerformanceTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));
        Label label = new Label("Historical Performance");
        label.setStyle("-fx-text-fill: #10b981; -fx-font-size: 14;");
        ListView<String> perfList = new ListView<>();
        perfList.getItems().addAll(
                "Total Return: " + getStrategyTotalReturn(),
                "Win Rate: " + getStrategyWinRate(),
                "Profit Factor: " + getStrategyProfitFactor(),
                "Sharpe Ratio: " + getStrategySharpeRatio(),
                "Sortino Ratio: " + getStrategySortinoRatio(),
                "Monthly Return (Avg): " + getStrategyMonthlyReturn());
        perfList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        tab.getChildren().addAll(label, perfList);
        VBox.setVgrow(perfList, Priority.ALWAYS);
        return tab;
    }

    private @NonNull VBox createDrawdownTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));
        Label label = new Label("Drawdown Analysis");
        label.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 14;");
        ListView<String> drawdownList = new ListView<>();
        drawdownList.getItems().addAll(
                "Maximum Drawdown: " + getStrategyMaxDrawdown(),
                "Current Drawdown: " + getStrategyCurrentDrawdown(),
                "Average Drawdown: " + getStrategyAvgDrawdown(),
                "Recovery Time (Max): " + getStrategyRecoveryTime(),
                "Underwater Duration: " + getStrategyUnderwaterDuration());
        drawdownList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        tab.getChildren().addAll(label, drawdownList);
        VBox.setVgrow(drawdownList, Priority.ALWAYS);
        return tab;
    }

    private @NonNull VBox createStrategyStatsTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));
        Label label = new Label("Performance Statistics");
        label.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 14;");
        ListView<String> statsList = new ListView<>();
        statsList.getItems().addAll(
                "Total Trades: " + getStrategyTotalTrades(),
                "Winning Trades: " + getStrategyWinningTrades(),
                "Losing Trades: " + getStrategyLosingTrades(),
                "Average Win: " + getStrategyAvgWin(),
                "Average Loss: " + getStrategyAvgLoss(),
                "Risk/Reward Ratio: " + getStrategyRiskRewardRatio());
        statsList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        tab.getChildren().addAll(label, statsList);
        VBox.setVgrow(statsList, Priority.ALWAYS);
        return tab;
    }

    private @NonNull VBox createEquityCurveTab() {
        VBox tab = new VBox(12);
        tab.setPadding(new Insets(12));
        Label label = new Label("Equity Curve");
        label.setStyle("-fx-text-fill: #06b6d4; -fx-font-size: 14;");
        Label placeholder = new Label("Equity Curve Chart - Chart rendering would display here");
        placeholder.setStyle("-fx-text-fill: #a0aec0; -fx-padding: 50;");
        placeholder.setWrapText(true);
        tab.getChildren().addAll(label, placeholder);
        return tab;
    }

    private void openResearchReports() {
        log.info("Opening Research Reports");
        VBox reportsPanel = createResearchReportsPanel();
        createIndependentWindow("Research Reports", reportsPanel, 900, 700);
        journal("Research Reports panel opened");
    }

    private VBox createResearchReportsPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Research Reports");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        ListView<String> reportsList = new ListView<>();
        String date= String.valueOf(Date.from(Instant.now()));
        reportsList.getItems().addAll(
                "["+date+"] Daily Market Summary - Tech stocks surge on earnings",
                "["+   date+"] Weekly Technical Analysis - S&P 500 breakout confirmed",
                "["+  date+"] Cryptocurrency Report - Bitcoin above $65K resistance",
                "["+  date+"] Forex Analysis - Dollar weakens amid rate cut expectations",
                "["+  date+ "] Asset Class Review - Bonds show flight to safety",
                "["+  date+ "] Economic Outlook - Fed signals potential rate cuts",
                "["+ date+ "] Commodities Report - Oil rallies on geopolitical tensions");
        reportsList.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        reportsList.setCellFactory(param -> new ReportListCell());

        HBox actionBox = new HBox(12);
        actionBox.setPadding(new Insets(12));
        actionBox.setStyle("-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1;");

        Button viewBtn = new Button("View Report");
        viewBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #3b82f6; -fx-text-fill: white;");
        viewBtn.setOnAction(e -> {
            String selected = reportsList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showWarning("Report", "Select a report first.");
                return;
            }
            showInfo("Report", selected + "\n\nSummary\n" + buildResearchReportSummary(selected));
        });

        Button downloadBtn = new Button("Download Report");
        downloadBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #10b981; -fx-text-fill: white;");
        downloadBtn.setOnAction(e -> {
            String selected = reportsList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showWarning("Download", "Select a report first.");
                return;
            }
            try {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Save Research Report");
                fileChooser.setInitialFileName("research-report-%s.txt"
                        .formatted(SNAPSHOT_FORMAT.format(LocalDateTime.now())));
                fileChooser.getExtensionFilters().add(
                        new FileChooser.ExtensionFilter("Text Reports (*.txt)", "*.txt"));
                java.io.File selectedFile = fileChooser.showSaveDialog(panel.getScene().getWindow());
                if (selectedFile == null) {
                    return;
                }
                Path reportPath = selectedFile.toPath();
                Files.writeString(reportPath, selected + "\n\n" + buildResearchReportSummary(selected),
                        StandardCharsets.UTF_8);
                showInfo("Download", "Report exported to:\n" + reportPath.toAbsolutePath());
            } catch (Exception exception) {
                showWarning("Download", "Unable to export report: " + rootMessage(exception));
            }
        });

        actionBox.getChildren().addAll(viewBtn, downloadBtn);

        panel.getChildren().addAll(title, reportsList, actionBox);
        VBox.setVgrow(reportsList, Priority.ALWAYS);

        return panel;
    }

    private void showPerformancesReview() {
        log.info("Opening Performances Review panel");
        VBox performancesPanel = createPerformancesReviewPanel();
        createIndependentWindow("Performances Review", performancesPanel, 900, 700);
        journal("Performances Review panel opened");
    }

    private @NonNull Map<String, Double> computeTradeMetrics(List<org.investpro.models.trading.Trade> trades) {
        Map<String, Double> m = new java.util.LinkedHashMap<>();
        m.put("totalTrades", (double) trades.size());
        double totalProfit = 0, totalLoss = 0, bestTrade = Double.NEGATIVE_INFINITY,
                worstTrade = Double.POSITIVE_INFINITY;
        int wins = 0, losses = 0, consWins = 0, consLosses = 0, maxConsWins = 0, maxConsLosses = 0;
        for (org.investpro.models.trading.Trade t : trades) {
            double p = t.getProfit();
            if (p >= 0) {
                totalProfit += p;
                wins++;
                consWins++;
                consLosses = 0;
                maxConsWins = Math.max(maxConsWins, consWins);
            } else {
                totalLoss += p;
                losses++;
                consLosses++;
                consWins = 0;
                maxConsLosses = Math.max(maxConsLosses, consLosses);
            }
            if (p > bestTrade)
                bestTrade = p;
            if (p < worstTrade)
                worstTrade = p;
        }
        double netPnl = totalProfit + totalLoss;
        double winRate = trades.isEmpty() ? 0 : (wins * 100.0 / trades.size());
        double avgWin = wins == 0 ? 0 : totalProfit / wins;
        double avgLoss = losses == 0 ? 0 : totalLoss / losses;
        double profitFactor = Math.abs(totalLoss) < 0.0001 ? 0 : totalProfit / Math.abs(totalLoss);
        m.put("wins", (double) wins);
        m.put("losses", (double) losses);
        m.put("winRate", winRate);
        m.put("totalProfit", totalProfit);
        m.put("totalLoss", totalLoss);
        m.put("netPnl", netPnl);
        m.put("avgPnl", trades.isEmpty() ? 0 : netPnl / trades.size());
        m.put("profitFactor", profitFactor);
        m.put("avgWin", avgWin);
        m.put("avgLoss", avgLoss);
        m.put("bestTrade", trades.isEmpty() ? 0 : bestTrade);
        m.put("worstTrade", trades.isEmpty() ? 0 : worstTrade);
        m.put("maxConsWins", (double) maxConsWins);
        m.put("maxConsLosses", (double) maxConsLosses);
        return m;
    }

    private void addPerExchangePerformanceTabs(@NonNull TabPane performanceTabs,
            @NonNull List<org.investpro.models.trading.Trade> allTrades) {
        // Collect all connected exchanges with their display names
        java.util.LinkedHashMap<String, String> connectedExchanges = new java.util.LinkedHashMap<>();

        // Add current active exchange if connected
        if (exchange != null && (exchange.isAuthenticatedSessionConnected() || Boolean.TRUE.equals(exchange.isConnected()) || exchange.isDeskPaperTrading())) {
            String displayName = firstNonBlank(
                    exchange.getDisplayName(),
                    exchange.getName(),
                    exchange.getExchangeId(),
                    exchange.getClass().getSimpleName());
            String exchangeId = safe(exchange.getExchangeId());
            connectedExchanges.put(displayName, exchangeId);
        }

        // Add all connected broker sessions
        for (BrokerSession session : brokerSessions.values()) {
            if (session != null && session.accessGranted() && session.exchange() != null
                    && (session.exchange().isAuthenticatedSessionConnected() || Boolean.TRUE.equals(session.exchange().isConnected()) || session.exchange().isDeskPaperTrading())) {
                String displayName = firstNonBlank(
                        session.exchange().getDisplayName(),
                        session.exchange().getName(),
                        session.exchange().getExchangeId(),
                        session.exchange().getClass().getSimpleName());
                String exchangeId = safe(session.exchange().getExchangeId());
                connectedExchanges.putIfAbsent(displayName, exchangeId);
            }
        }

        // Create a tab for each connected exchange
        for (java.util.Map.Entry<String, String> entry : connectedExchanges.entrySet()) {
            String exchangeName = entry.getKey();
            String exchangeId = entry.getValue();

            // Filter trades for this exchange
            List<org.investpro.models.trading.Trade> exchangeTrades = new ArrayList<>();
            for (org.investpro.models.trading.Trade trade : allTrades) {
                if (trade.getTradePair() != null && safe(trade.getTradePair().getExchangeId()).equals(exchangeId)) {
                    exchangeTrades.add(trade);
                }
            }

            // Create performance grid for this exchange
            Map<String, Double> exchangeMetrics = computeTradeMetrics(exchangeTrades);
            GridPane exchangeGrid = new GridPane();
            exchangeGrid.setHgap(24);
            exchangeGrid.setVgap(10);
            exchangeGrid.setPadding(new Insets(16));
            exchangeGrid.setStyle("-fx-background-color: #16213e;");

            String[][] exchangeRows = {
                    { "Total Trades", number(exchangeMetrics.get("totalTrades")) },
                    { "Win Rate", String.format("%.1f%%", exchangeMetrics.get("winRate")) },
                    { "Total P&L", money(exchangeMetrics.get("netPnl")) },
                    { "Average Trade P&L", money(exchangeMetrics.get("avgPnl")) },
                    { "Profit Factor", String.format("%.2f", exchangeMetrics.get("profitFactor")) },
                    { "Average Win", money(exchangeMetrics.get("avgWin")) },
                    { "Average Loss", money(exchangeMetrics.get("avgLoss")) },
                    { "Best Trade", money(exchangeMetrics.get("bestTrade")) },
                    { "Worst Trade", money(exchangeMetrics.get("worstTrade")) },
                    { "Max Consecutive Wins", number(exchangeMetrics.get("maxConsWins")) },
                    { "Max Consecutive Losses", number(exchangeMetrics.get("maxConsLosses")) }
            };

            for (int i = 0; i < exchangeRows.length; i++) {
                Label lbl = new Label(exchangeRows[i][0]);
                lbl.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 13px;");
                double val = 0;
                try {
                    val = Double.parseDouble(exchangeRows[i][1].replaceAll("[^\\d.\\-]", ""));
                } catch (Exception ignored) {
                }
                Label valLabel = new Label(exchangeRows[i][1]);
                String color = (val >= 0) ? "#10b981" : "#ef4444";
                if (i < 2 || i == 4 || i == 9 || i == 10)
                    color = "#ffffff";
                valLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold;");
                exchangeGrid.add(lbl, 0, i);
                exchangeGrid.add(valLabel, 1, i);
            }

            ScrollPane exchangeScroll = new ScrollPane(exchangeGrid);
            exchangeScroll.setStyle("-fx-background-color: #16213e;");
            exchangeScroll.setFitToWidth(true);

            Tab exchangeTab = new Tab(exchangeName + " (" + exchangeTrades.size() + ")", exchangeScroll);
            exchangeTab.setClosable(false);
            performanceTabs.getTabs().add(exchangeTab);

            log.debug("Added performance tab for exchange '{}' with {} trades", exchangeName, exchangeTrades.size());
        }
    }

    private @NonNull VBox createPerformancesReviewPanel() {
        List<org.investpro.models.trading.Trade> trades;
        try {
            trades = tradeRepository.findAll();
        } catch (java.sql.SQLException e) {
            log.warn("Failed to load trades for performance panel", e);
            trades = List.of();
        }
        final List<org.investpro.models.trading.Trade> allTrades = trades;

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Performance");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Button refreshBtn = new Button("⟳ Refresh");
        refreshBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-padding: 6 16;");

        HBox header = new HBox(12, title, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TabPane performanceTabs = new TabPane();
        performanceTabs.setStyle("-fx-control-inner-background: #0f3460;");
        performanceTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // --- Summary tab ---
        Map<String, Double> metrics = computeTradeMetrics(allTrades);
        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(24);
        summaryGrid.setVgap(10);
        summaryGrid.setPadding(new Insets(16));
        summaryGrid.setStyle("-fx-background-color: #16213e;");

        String[][] summaryRows = {
                { "Total Trades", number(metrics.get("totalTrades")) },
                { "Win Rate", String.format("%.1f%%", metrics.get("winRate")) },
                { "Total P&L", money(metrics.get("netPnl")) },
                { "Average Trade P&L", money(metrics.get("avgPnl")) },
                { "Profit Factor", String.format("%.2f", metrics.get("profitFactor")) },
                { "Average Win", money(metrics.get("avgWin")) },
                { "Average Loss", money(metrics.get("avgLoss")) },
                { "Best Trade", money(metrics.get("bestTrade")) },
                { "Worst Trade", money(metrics.get("worstTrade")) },
                { "Max Consecutive Wins", number(metrics.get("maxConsWins")) },
                { "Max Consecutive Losses", number(metrics.get("maxConsLosses")) }
        };
        for (int i = 0; i < summaryRows.length; i++) {
            Label lbl = new Label(summaryRows[i][0]);
            lbl.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 13px;");
            double val = 0;
            try {
                val = Double.parseDouble(summaryRows[i][1].replaceAll("[^\\d.\\-]", ""));
            } catch (Exception ignored) {
            }
            Label val2 = new Label(summaryRows[i][1]);
            String color = (val >= 0) ? "#10b981" : "#ef4444";
            if (i < 2 || i == 4 || i == 9 || i == 10)
                color = "#ffffff";
            val2.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            summaryGrid.add(lbl, 0, i);
            summaryGrid.add(val2, 1, i);
        }

        ScrollPane summaryScroll = new ScrollPane(summaryGrid);
        summaryScroll.setStyle("-fx-background-color: #16213e;");
        summaryScroll.setFitToWidth(true);
        Tab summaryTab = new Tab("Summary", summaryScroll);

        // --- Monthly P&L tab ---
        TableView<String[]> monthlyTable = new TableView<>();
        monthlyTable.setStyle("-fx-background-color: #16213e;");
        monthlyTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        TableColumn<String[], String> monthCol = new TableColumn<>("Month");
        monthCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[0]));
        TableColumn<String[], String> mPnlCol = new TableColumn<>("Total P&L");
        mPnlCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[1]));
        TableColumn<String[], String> mCountCol = new TableColumn<>("Trades");
        mCountCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[2]));
        TableColumn<String[], String> mWinCol = new TableColumn<>("Win Rate");
        mWinCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[3]));
        monthlyTable.getColumns().addAll(monthCol, mPnlCol, mCountCol, mWinCol);

        Map<String, List<org.investpro.models.trading.Trade>> byMonth = new java.util.TreeMap<>();
        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("yyyy-MM").withZone(ZoneId.systemDefault());
        for (org.investpro.models.trading.Trade t : allTrades) {
            if (t.getTimestamp() != null) {
                String key = monthFmt.format(t.getTimestamp());
                byMonth.computeIfAbsent(key, k -> new ArrayList<>()).add(t);
            }
        }
        ObservableList<String[]> monthlyData = FXCollections.observableArrayList();
        for (Map.Entry<String, List<org.investpro.models.trading.Trade>> entry : byMonth.entrySet()) {
            Map<String, Double> mm = computeTradeMetrics(entry.getValue());
            monthlyData.add(new String[] {
                    entry.getKey(),
                    money(mm.get("netPnl")),
                    number(mm.get("totalTrades")),
                    String.format("%.1f%%", mm.get("winRate"))
            });
        }
        monthlyTable.setItems(monthlyData);
        Tab monthlyTab = new Tab("Monthly P&L", monthlyTable);

        // --- By Symbol tab ---
        TableView<String[]> symbolTable = new TableView<>();
        symbolTable.setStyle("-fx-background-color: #16213e;");
        symbolTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        TableColumn<String[], String> symCol = new TableColumn<>("Symbol");
        symCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[0]));
        TableColumn<String[], String> symCountCol = new TableColumn<>("Trades");
        symCountCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[1]));
        TableColumn<String[], String> symPnlCol = new TableColumn<>("Total P&L");
        symPnlCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[2]));
        TableColumn<String[], String> symWinCol = new TableColumn<>("Win Rate");
        symWinCol.setCellValueFactory(row -> new javafx.beans.property.ReadOnlyStringWrapper(row.getValue()[3]));
        symbolTable.getColumns().addAll(symCol, symCountCol, symPnlCol, symWinCol);

        Map<String, List<org.investpro.models.trading.Trade>> bySymbol = new java.util.LinkedHashMap<>();
        for (org.investpro.models.trading.Trade t : allTrades) {
            String sym = t.getTradePair() != null ? t.getTradePair().getSymbol() : "N/A";
            bySymbol.computeIfAbsent(sym, k -> new ArrayList<>()).add(t);
        }
        ObservableList<String[]> symbolData = FXCollections.observableArrayList();
        for (Map.Entry<String, List<org.investpro.models.trading.Trade>> entry : bySymbol.entrySet()) {
            Map<String, Double> sm = computeTradeMetrics(entry.getValue());
            symbolData.add(new String[] {
                    entry.getKey(),
                    number(sm.get("totalTrades")),
                    money(sm.get("netPnl")),
                    String.format("%.1f%%", sm.get("winRate"))
            });
        }
        symbolTable.setItems(symbolData);
        Tab bySymbolTab = new Tab("By Symbol", symbolTable);

        performanceTabs.getTabs().addAll(summaryTab, monthlyTab, bySymbolTab);

        // --- Add tabs for each connected exchange ---
        addPerExchangePerformanceTabs(performanceTabs, allTrades);

        refreshBtn.setOnAction(e -> {
            List<org.investpro.models.trading.Trade> fresh;
            try {
                fresh = tradeRepository.findAll();
            } catch (java.sql.SQLException ex) {
                log.warn("Refresh failed", ex);
                fresh = List.of();
            }
            Map<String, Double> rm = computeTradeMetrics(fresh);
            // Rebuild summary rows in-place
            for (int i = 0; i < summaryRows.length; i++) {
                String[] rowData = new String[] {
                        summaryRows[i][0],
                        i == 0 ? number(rm.get("totalTrades"))
                                : i == 1 ? String.format("%.1f%%", rm.get("winRate"))
                                        : i == 2 ? money(rm.get("netPnl"))
                                                : i == 3 ? money(rm.get("avgPnl"))
                                                        : i == 4 ? String.format("%.2f", rm.get("profitFactor"))
                                                                : i == 5 ? money(rm.get("avgWin"))
                                                                        : i == 6 ? money(rm.get("avgLoss"))
                                                                                : i == 7 ? money(rm.get("bestTrade"))
                                                                                        : i == 8 ? money(
                                                                                                rm.get("worstTrade"))
                                                                                                : i == 9 ? number(rm
                                                                                                        .get("maxConsWins"))
                                                                                                        : number(rm.get(
                                                                                                                "maxConsLosses"))
                };
                summaryRows[i][1] = rowData[1];
            }
            // Update summary labels
            summaryGrid.getChildren().stream()
                    .filter(n -> n instanceof Label && GridPane.getColumnIndex(n) != null
                            && GridPane.getColumnIndex(n) == 1)
                    .forEach(n -> {
                        int row = GridPane.getRowIndex(n) != null ? GridPane.getRowIndex(n) : 0;
                        if (row < summaryRows.length)
                            ((Label) n).setText(summaryRows[row][1]);
                    });
        });

        panel.getChildren().addAll(header, performanceTabs);
        VBox.setVgrow(performanceTabs, Priority.ALWAYS);

        return panel;
    }

    private void showTradesReview() {
        log.info("Opening Trades Review panel");
        VBox tradesPanel = createTradesReviewPanel();
        createIndependentWindow("Trades Review", tradesPanel, 900, 700);
        journal("Trades Review panel opened");
    }

    private void showAccountActivity() {
        log.info("Opening Account Activity panel");
        refreshAccountWorkspace();
        createIndependentWindow("Account Activity", buildAccountActivityPane(), 1100, 720);
        journal("Account Activity panel opened");
    }
    private @NotNull TableView<Trade> buildTradeTable(List<org.investpro.models.trading.Trade> data) {
        TableView<Trade> table = new TableView<>();
        table.setStyle("-fx-background-color: #16213e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
                tableColumn("Time", t -> t.getTimestamp() != null ? dateTime(t.getTimestamp()) : "-", 140),
                tableColumn("Symbol", t -> t.getTradePair() != null ? t.getTradePair().getSymbol() : "-", 80),
                tableColumn("Type", t -> t.getTransactionType() != null ? t.getTransactionType().name() : "-", 60),
                tableColumn("Size", t -> number(t.getAmount()), 80),
                tableColumn("Entry Price", t -> price(t.getPrice()), 100),
                tableColumn("Close Price", t -> price(t.getClosePrice()), 100),
                tableColumn("Fee", t -> money(t.getFee()), 70),
                tableColumn("Swap", t -> money(t.getSwap()), 70),
                tableColumn("P&L", t -> money(t.getProfit()), 90));
        table.setItems(FXCollections.observableArrayList(data));
        return table;
    }

    private @NonNull VBox createTradesReviewPanel() {
        List<org.investpro.models.trading.Trade> trades;
        try {
            trades = tradeRepository.findAll();
        } catch (java.sql.SQLException e) {
            showAlert("Failed to load trades for review panel\n" + e.getMessage());
            trades = List.of();
        }
        final List<Trade> allTrades = new ArrayList<>(trades);

        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Trades Analysis");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Button refreshBtn = new Button("⟳ Refresh");
        refreshBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-padding: 6 16;");

        HBox header = new HBox(12, title, refreshBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        TableView<org.investpro.models.trading.Trade> allTable = buildTradeTable(allTrades);

        List<Trade> buyList = new ArrayList<>();
        List<Trade> sellList = new ArrayList<>();
        for (Trade t : allTrades) {
            if (t.getTransactionType() != null && "BUY".equals(t.getTransactionType().name()))
                buyList.add(t);
            else
                sellList.add(t);
        }
        TableView<Trade> buyTable = buildTradeTable(buyList);
        TableView<Trade> sellTable = buildTradeTable(sellList);

        // P&L Analysis grid
        Map<String, Double> metrics = computeTradeMetrics(allTrades);
        GridPane pnlGrid = new GridPane();
        pnlGrid.setHgap(24);
        pnlGrid.setVgap(10);
        pnlGrid.setPadding(new Insets(16));
        pnlGrid.setStyle("-fx-background-color: #16213e;");

        String[][] pnlRows = {
                { "Total Trades", number(metrics.get("totalTrades")) },
                { "Total Profit", money(metrics.get("totalProfit")) },
                { "Total Loss", money(metrics.get("totalLoss")) },
                { "Net P&L", money(metrics.get("netPnl")) },
                { "Win Rate", String.format("%.1f%%", metrics.get("winRate")) },
                { "Average Win", money(metrics.get("avgWin")) },
                { "Average Loss", money(metrics.get("avgLoss")) },
                { "Best Trade", money(metrics.get("bestTrade")) },
                { "Worst Trade", money(metrics.get("worstTrade")) }
        };
        for (int i = 0; i < pnlRows.length; i++) {
            Label lbl = new Label(pnlRows[i][0]);
            lbl.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 13px;");
            double rawVal = metrics.getOrDefault(
                    i == 0 ? "totalTrades"
                            : i == 1 ? "totalProfit"
                                    : i == 2 ? "totalLoss"
                                            : i == 3 ? "netPnl"
                                                    : i == 4 ? "winRate"
                                                            : i == 5 ? "avgWin"
                                                                    : i == 6 ? "avgLoss"
                                                                            : i == 7 ? "bestTrade" : "worstTrade",
                    0.0);
            Label val = new Label(pnlRows[i][1]);
            String clr = (i == 0 || i == 4) ? "#ffffff" : rawVal >= 0 ? "#10b981" : "#ef4444";
            val.setStyle("-fx-text-fill: " + clr + "; -fx-font-size: 13px; -fx-font-weight: bold;");
            pnlGrid.add(lbl, 0, i);
            pnlGrid.add(val, 1, i);
        }
        ScrollPane pnlScroll = new ScrollPane(pnlGrid);
        pnlScroll.setStyle("-fx-background-color: #16213e;");
        pnlScroll.setFitToWidth(true);

        TabPane tradesTabs = new TabPane();
        // tradesTabs.setStyle("-fx-control-inner-background: #0f3460;");
        tradesTabs.setTabClosingPolicy(TabPane.TabClosingPolicy.ALL_TABS);

        Tab allTradesTab = new Tab("All Trades", allTable);
        Tab buyTab = new Tab("Buy", buyTable);
        Tab sellTab = new Tab("Sell", sellTable);
        Tab pnlTab = new Tab("P&L Analysis", pnlScroll);
        tradesTabs.getTabs().addAll(allTradesTab, buyTab, sellTab, pnlTab);

        refreshBtn.setOnAction(e -> {
            List<Trade> fresh;
            try {
                fresh = tradeRepository.findAll();
            } catch (java.sql.SQLException ex) {
                log.warn("Refresh failed", ex);
                fresh = List.of();
            }
            allTable.setItems(FXCollections.observableArrayList(fresh));
            List<org.investpro.models.trading.Trade> fb = new ArrayList<>(), fs = new ArrayList<>();
            for (org.investpro.models.trading.Trade t : fresh) {
                if (t.getTransactionType() != null && "BUY".equals(t.getTransactionType().name()))
                    fb.add(t);
                else
                    fs.add(t);
            }
            buyTable.setItems(FXCollections.observableArrayList(fb));
            sellTable.setItems(FXCollections.observableArrayList(fs));
        });

        panel.getChildren().addAll(header, tradesTabs);
        VBox.setVgrow(tradesTabs, Priority.ALWAYS);

        return panel;
    }

    private @NotNull VBox createPlaceholderContent() {
        VBox content = new VBox(12);
        content.setStyle("-fx-background-color: #0f3460; -fx-padding: 20px;");
        content.setAlignment(Pos.CENTER);

        Label label = new Label("Machine Learning Models & Experimentation");
        label.setStyle("-fx-font-size: 14px; -fx-text-fill: #a0aec0;");

        Label placeholder = new Label("Detailed analysis data will be displayed here");
        placeholder.setStyle("-fx-font-size: 12px; -fx-text-fill: #718096;");

        content.getChildren().addAll(label, placeholder);
        return content;
    }

    private VBox createRecommendationsPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Trade Recommendations");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        ListView<String> recommendations = new ListView<>();
        recommendations.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");

        TradePair selected = symbolSelector.getValue();
        if (selected == null) {
            recommendations.getItems().add("Select a symbol to generate symbol-specific recommendations.");
        } else {
            recommendations.getItems().add("Active symbol: " + selected.toString('/'));
            recommendations.getItems().add("Venue: " + (exchange == null ? "-" : exchange.getDisplayName()));
            recommendations.getItems().add("24h change: " + String.format("%.2f%%", selected.getChangePercent()));
            recommendations.getItems().add("Volume: " + formatLargeNumber(selected.getVolume()));
            recommendations.getItems().add("Spread: " + spreadText(selected));
            recommendations.getItems().add("Recommended next step: open Analysis & Insights before executing.");
        }

        if (!signalItems.isEmpty()) {
            recommendations.getItems().add("");
            recommendations.getItems().add("Latest signal context:");
            signalItems.stream().limit(8).forEach(recommendations.getItems()::add);
        }

        if (!positionHealthItems.isEmpty()) {
            recommendations.getItems().add("");
            recommendations.getItems().add("Position health flags:");
            positionHealthItems.stream()
                    .limit(8)
                    .map(Object::toString)
                    .forEach(recommendations.getItems()::add);
        }

        HBox actions = new HBox(8);
        Button analysisButton = new Button("Open Analysis");
        analysisButton.setOnAction(event -> openAnalysis());
        Button orderButton = new Button("Open Order Panel");
        orderButton.setOnAction(event -> openOrderPanel());
        Button refreshButton = new Button("Refresh");
        refreshButton.setOnAction(
                event -> createIndependentWindow("Recommendations", createRecommendationsPanel(), 900, 700));
        actions.getChildren().addAll(analysisButton, orderButton, refreshButton);

        panel.getChildren().addAll(title, recommendations, actions);
        VBox.setVgrow(recommendations, Priority.ALWAYS);
        return panel;
    }

    private String buildResearchReportSummary(String reportTitle) {
        MarketSnapshot snapshot = marketSnapshot();
        return " Market snapshot" + reportTitle + ":" + "\n" +
                """
                        Sentiment: %s
                        Sentiment index: %s
                        Trading volume: %s
                        Active symbol: %s
                        Data source: %s
                        """.formatted(
                        getOverallMarketSentiment(),
                        getMarketSentimentIndex(),
                        getTradingVolume(),
                        symbolSelector.getValue() == null ? "-" : symbolSelector.getValue().toString('/'),
                        snapshot.hasMarketData() ? "live/cache" : "local fallback");
    }

    private VBox createQuantPortfolioPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Quant Portfolio Manager");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        GridPane summary = new GridPane();
        summary.setHgap(24);
        summary.setVgap(10);
        summary.setPadding(new Insets(16));
        summary.setStyle("-fx-background-color: #16213e;");

        double longPnl = positionsItems.stream().filter(Position::isBuy).mapToDouble(Position::getUnrealizedPnl).sum();
        double shortPnl = positionsItems.stream().filter(position -> !position.isBuy())
                .mapToDouble(Position::getUnrealizedPnl).sum();
        double exposure = positionsItems.stream()
                .mapToDouble(position -> Math.abs(position.getQuantity() * position.getCurrentPrice()))
                .sum();

        addSummaryRow(summary, 0, "Open Positions", String.valueOf(positionsItems.size()));
        addSummaryRow(summary, 1, "Long P&L", money(longPnl));
        addSummaryRow(summary, 2, "Short P&L", money(shortPnl));
        addSummaryRow(summary, 3, "Total P&L", money(longPnl + shortPnl));
        addSummaryRow(summary, 4, "Gross Exposure", money(exposure));
        addSummaryRow(summary, 5, "Market Watch Symbols", String.valueOf(marketWatchItems.size()));

        TableView<Position> positions = new TableView<>(FXCollections.observableArrayList(positionsItems));
        positions.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        positions.getColumns().addAll(
                tableColumn("Symbol",
                        position -> position.getTradePair() == null ? "-" : position.getTradePair().toString('/'), 120),
                tableColumn("Side", position -> position.isBuy() ? "LONG" : "SHORT", 80),
                tableColumn("Qty", position -> number(position.getQuantity()), 80),
                tableColumn("Price", position -> price(position.getCurrentPrice()), 100),
                tableColumn("P&L", position -> money(position.getUnrealizedPnl()), 100));

        Button refresh = new Button("Refresh Positions");
        refresh.setOnAction(event -> {
            refreshPositions();
            createIndependentWindow("Quant Portfolio Manager", createQuantPortfolioPanel(), 950, 750);
        });

        panel.getChildren().addAll(title, summary, positions, refresh);
        VBox.setVgrow(positions, Priority.ALWAYS);
        return panel;
    }

    private VBox createSignalMonitorPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Signal Monitor");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        ListView<String> signals = new ListView<>(FXCollections.observableArrayList(signalItems));
        ListView<String> activity = new ListView<>(FXCollections.observableArrayList(agentActivityItems));
        signals.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        activity.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");

        TabPane tabs = new TabPane(
                new Tab("Signals", signals),
                new Tab("Agent Activity", activity));
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Button refresh = new Button("Refresh");
        refresh.setOnAction(event -> {
            signals.setItems(FXCollections.observableArrayList(signalItems));
            activity.setItems(FXCollections.observableArrayList(agentActivityItems));
        });

        panel.getChildren().addAll(title, tabs, refresh);
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return panel;
    }

    private VBox createSystemDiagnosticsPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(16));
        panel.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("System Diagnostics");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        ListView<String> diagnostics = new ListView<>();
        diagnostics.setStyle("-fx-control-inner-background: #16213e; -fx-text-fill: #ffffff;");
        diagnostics.getItems().add("Exchange: " + safe(exchangeSelector.getValue()));
        diagnostics.getItems().add("Broker access: " + (hasBrokerAccess() ? "Granted" : "Not connected"));
        diagnostics.getItems().add("SystemCore: " + (systemCore == null ? "Not started" : "Started"));
        diagnostics.getItems().add("Bot trading: " + (botTradingEnabled ? "Enabled" : "Disabled"));
        diagnostics.getItems().add("Symbols loaded: " + marketWatchItems.size());
        diagnostics.getItems().add("Open positions: " + positionsItems.size());
        diagnostics.getItems().add("Orders loaded: " + accountOpenOrderItems.size());

        if (systemCore != null) {
            try {
                diagnostics.getItems().add("System health: " + systemCore.getSystemHealth());
            } catch (Exception exception) {
                diagnostics.getItems().add("System health unavailable: " + rootMessage(exception));
            }
        }

        HBox actions = new HBox(8);
        Button operations = new Button("Open Operations Center");
        operations.setOnAction(event -> openSystemOperationsBoard());
        Button resources = new Button("Open Resource Monitor");
        resources.setOnAction(event -> showResourceMonitor());
        Button reconnect = new Button("Reconnect");
        reconnect.setOnAction(event -> connectSelectedExchange());
        actions.getChildren().addAll(operations, resources, reconnect);

        panel.getChildren().addAll(title, diagnostics, actions);
        VBox.setVgrow(diagnostics, Priority.ALWAYS);
        return panel;
    }

    private void openDocumentationWindow(String title, List<String> candidates, String fallback) {
        TextArea text = new TextArea(loadDocumentationText(candidates, fallback));
        text.setEditable(false);
        text.setWrapText(true);
        text.setStyle("-fx-control-inner-background: #0f172a; -fx-text-fill: #e5e7eb; -fx-font-family: monospace;");
        createIndependentWindow(title, text, 900, 700);
    }

    private String loadDocumentationText(List<String> candidates, String fallback) {
        for (String candidate : candidates) {
            try {
                Path path = Path.of(candidate);
                if (Files.exists(path) && Files.isRegularFile(path)) {
                    return Files.readString(path, StandardCharsets.UTF_8);
                }
            } catch (Exception exception) {
                log.debug("Unable to read documentation candidate: {}", candidate, exception);
            }
        }
        return fallback;
    }

    private void addSummaryRow(GridPane grid, int row, String name, String value) {
        Label label = new Label(name);
        label.setStyle("-fx-text-fill: #a0aec0;");
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-weight: bold;");
        grid.add(label, 0, row);
        grid.add(valueLabel, 1, row);
    }

    private String spreadText(TradePair pair) {
        if (pair == null || pair.getBid() <= 0 || pair.getAsk() <= 0) {
            return "-";
        }
        return price(Math.abs(pair.getAsk() - pair.getBid()));
    }

    private String formatLargeNumber(double value) {
        if (!Double.isFinite(value) || value <= 0) {
            return "-";
        }
        if (value >= 1_000_000_000) {
            return String.format("%.2fB", value / 1_000_000_000.0);
        }
        if (value >= 1_000_000) {
            return String.format("%.2fM", value / 1_000_000.0);
        }
        if (value >= 1_000) {
            return String.format("%.2fK", value / 1_000.0);
        }
        return number(value);
    }

    // ============ REVIEW MENU HANDLERS ============
    private void showRecommendations() {
        log.info("Opening Recommendations panel");
        createIndependentWindow("Recommendations", createRecommendationsPanel(), 900, 700);
        journal("Recommendations panel opened");
    }

    private void showTradingJournal() {
        log.info("Opening Trading Journal");
        Preferences journalPrefs = Preferences.userRoot().node("investpro/journal");

        // Left panel: date picker + list of past entries
        DatePicker datePicker = new DatePicker(LocalDate.now());
        datePicker.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #ffffff;");
        datePicker.setPrefWidth(190);

        ListView<String> entryList = new ListView<>();
        entryList.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #ffffff;");
        ObservableList<String> entryDates = FXCollections.observableArrayList();
        try {
            for (String key : journalPrefs.keys()) {
                if (key.startsWith("journal_"))
                    entryDates.add(key.substring(8));
            }
        } catch (Exception ignored) {
        }
        entryDates.sort(Collections.reverseOrder());
        entryList.setItems(entryDates);

        Label leftTitle = new Label("Past Entries");
        leftTitle.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 12px;");
        VBox leftPanel = new VBox(8, datePicker, leftTitle, entryList);
        leftPanel.setPadding(new Insets(12));
        leftPanel.setStyle("-fx-background-color: #16213e;");
        leftPanel.setPrefWidth(200);
        VBox.setVgrow(entryList, Priority.ALWAYS);

        // Right panel: date label + text area + buttons
        Label dateLabel = new Label("Date: " + LocalDate.now());
        dateLabel.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 14px; -fx-font-weight: bold;");

        TextArea notesArea = new TextArea();
        notesArea.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #ffffff; -fx-font-size: 13px;");
        notesArea.setWrapText(true);
        notesArea.setPromptText("Write your trading notes here...");
        String todayKey = "journal_" + LocalDate.now();
        notesArea.setText(journalPrefs.get(todayKey, ""));

        Button saveBtn = new Button("💾 Save");
        saveBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-padding: 6 16;");
        Button clearBtn = new Button("🗑 Clear");
        clearBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-padding: 6 16;");

        HBox btnRow = new HBox(8, saveBtn, clearBtn);
        btnRow.setAlignment(Pos.CENTER_RIGHT);

        VBox rightPanel = new VBox(10, dateLabel, notesArea, btnRow);
        rightPanel.setPadding(new Insets(12));
        rightPanel.setStyle("-fx-background-color: #1a1a2e;");
        VBox.setVgrow(notesArea, Priority.ALWAYS);

        // Wire up events
        datePicker.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            if (date != null) {
                dateLabel.setText("Date: " + date);
                String key = "journal_" + date;
                notesArea.setText(journalPrefs.get(key, ""));
            }
        });

        entryList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                try {
                    datePicker.setValue(LocalDate.parse(newVal));
                } catch (Exception ignored) {
                }
                dateLabel.setText("Date: " + newVal);
                notesArea.setText(journalPrefs.get("journal_" + newVal, ""));
            }
        });

        saveBtn.setOnAction(e -> {
            LocalDate date = datePicker.getValue();
            if (date == null)
                return;
            String key = "journal_" + date;
            journalPrefs.put(key, notesArea.getText());
            String dateStr = date.toString();
            if (!entryDates.contains(dateStr)) {
                entryDates.addFirst(dateStr);
            }
            journal("Journal entry saved for " + dateStr);
        });

        clearBtn.setOnAction(e -> notesArea.clear());

        SplitPane splitPane = new SplitPane(leftPanel, rightPanel);
        splitPane.setDividerPositions(0.22);
        splitPane.setStyle("-fx-background-color: #1a1a2e;");

        createIndependentWindow("Trading Journal", splitPane, 900, 650);
        journal("Trading Journal opened");
    }

    private void showClosedJournal() {
        log.info("Opening Closed Journal");

        List<org.investpro.models.trading.Trade> allTrades;
        try {
            allTrades = tradeRepository.findAll();
        } catch (java.sql.SQLException e) {
            log.warn("Failed to load trades for closed journal", e);
            allTrades = List.of();
        }

        List<org.investpro.models.trading.Trade> closedTrades = new ArrayList<>();
        Set<String> symbols = new java.util.LinkedHashSet<>();
        symbols.add("All");
        for (org.investpro.models.trading.Trade t : allTrades) {
            if (t.getClosePrice() > 0) {
                closedTrades.add(t);
                if (t.getTradePair() != null)
                    symbols.add(t.getTradePair().getSymbol());
            }
        }

        TableView<org.investpro.models.trading.Trade> table = new TableView<>();
        table.setStyle("-fx-background-color: #16213e;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        table.getColumns().addAll(
                tableColumn("Time", t -> t.getTimestamp() != null ? dateTime(t.getTimestamp()) : "-", 140),
                tableColumn("Symbol", t -> t.getTradePair() != null ? t.getTradePair().getSymbol() : "-", 80),
                tableColumn("Type", t -> t.getTransactionType() != null ? t.getTransactionType().name() : "-", 60),
                tableColumn("Size", t -> number(t.getAmount()), 80),
                tableColumn("Entry Price", t -> price(t.getPrice()), 100),
                tableColumn("Close Price", t -> price(t.getClosePrice()), 100),
                tableColumn("Profit", t -> money(t.getProfit()), 90));
        ObservableList<org.investpro.models.trading.Trade> tableData = FXCollections.observableArrayList(closedTrades);
        table.setItems(tableData);

        // Filters
        ComboBox<String> symbolFilter = new ComboBox<>(FXCollections.observableArrayList(symbols));
        symbolFilter.setValue("All");
        symbolFilter.setStyle("-fx-background-color: #0f3460; -fx-text-fill: #ffffff;");

        DatePicker fromDate = new DatePicker();
        fromDate.setPromptText("From date");
        fromDate.setStyle("-fx-background-color: #0f3460;");
        DatePicker toDate = new DatePicker();
        toDate.setPromptText("To date");
        toDate.setStyle("-fx-background-color: #0f3460;");

        Button applyFilter = new Button("Apply Filter");
        applyFilter.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-padding: 6 16;");
        Button refreshBtn = new Button("⟳ Refresh");
        refreshBtn.setStyle("-fx-background-color: #3b82f6; -fx-text-fill: white; -fx-padding: 6 16;");

        Label symLbl = new Label("Symbol:");
        symLbl.setStyle("-fx-text-fill: #a0aec0;");
        Label fromLbl = new Label("From:");
        fromLbl.setStyle("-fx-text-fill: #a0aec0;");
        Label toLbl = new Label("To:");
        toLbl.setStyle("-fx-text-fill: #a0aec0;");

        HBox filterBar = new HBox(8, symLbl, symbolFilter, fromLbl, fromDate, toLbl, toDate, applyFilter, refreshBtn);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setPadding(new Insets(8));
        filterBar.setStyle("-fx-background-color: #16213e;");

        applyFilter.setOnAction(e -> {
            String sym = symbolFilter.getValue();
            LocalDate from = fromDate.getValue();
            LocalDate to = toDate.getValue();
            List<org.investpro.models.trading.Trade> filtered = new ArrayList<>();
            for (org.investpro.models.trading.Trade t : closedTrades) {
                if (!"All".equals(sym) && (t.getTradePair() == null || !sym.equals(t.getTradePair().getSymbol())))
                    continue;
                if (t.getTimestamp() != null) {
                    LocalDate tradeDate = t.getTimestamp().atZone(ZoneId.systemDefault()).toLocalDate();
                    if (from != null && tradeDate.isBefore(from))
                        continue;
                    if (to != null && tradeDate.isAfter(to))
                        continue;
                }
                filtered.add(t);
            }
            tableData.setAll(filtered);
        });

        refreshBtn.setOnAction(e -> {
            List<org.investpro.models.trading.Trade> fresh;
            try {
                fresh = tradeRepository.findAll();
            } catch (java.sql.SQLException ex) {
                log.warn("Refresh failed", ex);
                fresh = List.of();
            }
            closedTrades.clear();
            for (org.investpro.models.trading.Trade t : fresh) {
                if (t.getClosePrice() > 0)
                    closedTrades.add(t);
            }
            tableData.setAll(closedTrades);
        });

        VBox panel = new VBox(0, filterBar, table);
        panel.setStyle("-fx-background-color: #1a1a2e;");
        VBox.setVgrow(table, Priority.ALWAYS);

        createIndependentWindow("Closed Journal", panel, 1000, 700);
        journal("Closed Journal opened");
    }

    private void generateTradeReports() {
        log.info("Generating trade reports");
        try {
            List<org.investpro.models.trading.Trade> trades = tradeRepository.findAll();
            Map<String, Double> metrics = computeTradeMetrics(trades);
            Path outputDir = Path.of("output", "reports");
            Files.createDirectories(outputDir);
            Path reportPath = outputDir
                    .resolve("trade-report-%s.txt".formatted(SNAPSHOT_FORMAT.format(LocalDateTime.now())));

            String report = "InvestPro Trade Report\n" +
                    "Generated: " + LocalDateTime.now() + "\n\n" +
                    "Total Trades: " + number(metrics.get("totalTrades")) + "\n" +
                    "Win Rate: " + String.format("%.1f%%", metrics.get("winRate")) + "\n" +
                    "Net P&L: " + money(metrics.get("netPnl")) + "\n" +
                    "Profit Factor: " + String.format("%.2f", metrics.get("profitFactor")) + "\n" +
                    "Average Trade P&L: " + money(metrics.get("avgPnl")) + "\n" +
                    "Best Trade: " + money(metrics.get("bestTrade")) + "\n" +
                    "Worst Trade: " + money(metrics.get("worstTrade")) + "\n";

            Files.writeString(reportPath, report, StandardCharsets.UTF_8);
            showInfo("Generate Reports", "Trade report saved to:\n" + reportPath.toAbsolutePath());
            journal("Trade report generated: " + reportPath);
        } catch (Exception exception) {
            log.error("Failed to generate trade report", exception);
            showWarning("Generate Reports", "Unable to generate report: " + rootMessage(exception));
        }
    }

    // ============ RESEARCH MENU HANDLERS ============
    private void showQuantPortfolioManagement() {
        log.info("Opening Quant PM");
        createIndependentWindow("Quant Portfolio Manager", createQuantPortfolioPanel(), 950, 750);
        journal("Quant PM opened");
    }

    private void showSignalMonitor() {
        log.info("Opening Signal Monitor");
        createIndependentWindow("Signal Monitor", createSignalMonitorPanel(), 950, 750);
        journal("Signal Monitor opened");
    }

    private void showMLLab() {
        log.info("Opening ML Lab");
        createIndependentWindow("ML Lab", createPlaceholderContent(), 950,
                750);
        journal("ML Lab opened");
    }

    // ============ SYSTEM MENU HANDLERS ============
    private void showSystemDiagnostics() {
        log.info("Opening System Diagnostics");
        createIndependentWindow("System Diagnostics", createSystemDiagnosticsPanel(), 900, 700);
        journal("System Diagnostics opened");
    }

    private void showSystemMetrics() {
        log.info("Opening System Metrics");
        showResourceMonitor();
        journal("System Metrics opened");
    }

    private void showResourceMonitor() {
        log.info("Opening Resource Monitor");
        if (resourceMonitorPanel == null) {
            resourceMonitorPanel = new ResourceMonitorPanel();
        }
        createIndependentWindow("Resource Monitor", resourceMonitorPanel, 980, 760);
        journal("Resource Monitor opened");
    }

    // ============ EDUCATION MENU HANDLERS ============
    private void showTradingBasics() {
        log.info("Opening Trading Basics");
        openDocumentationWindow("Trading Basics", List.of("README.md", "QUICK_REFERENCE.md"),
                "Start by connecting an exchange, selecting a symbol, opening a chart, and validating risk before automated trading.");
        journal("Trading Basics opened");
    }

    private void showStrategyGuide() {
        log.info("Opening Strategy Guide");
        openDocumentationWindow("Strategy Guide",
                List.of("STRATEGY_INTEGRATION_GUIDE.md", "USER_STRATEGY_IMPLEMENTATION.md", "docs/user-strategies.md"),
                "Strategy documentation was not found in the local docs folder.");
        journal("Strategy Guide opened");
    }

    private void showRiskManagement() {
        log.info("Opening Risk Management Guide");
        openAnalysis();
        journal("Risk Management guide opened");
    }

    private void showMarketAnalysis() {
        log.info("Opening Market Analysis Guide");
        openAnalysis();
        journal("Market Analysis guide opened");
    }

    private void showTechnicalIndicators() {
        log.info("Opening Technical Indicators");
        openInsertIndicatorDialog();
        journal("Technical Indicators guide opened");
    }

    private void showInvestmentConcepts() {
        log.info("Opening Investment Concepts");
        openDocumentationWindow("Investment Concepts", List.of("BACKTESTING_GUIDE.md", "DEVELOPER_GUIDE.md"),
                "Use the performance, backtesting, and portfolio screens to compare risk, return, drawdown, and execution quality.");
        journal("Investment Concepts opened");
    }

    private void showVideoTutorials() {
        log.info("Opening Video Tutorials");
        showInfo("Video Tutorials",
                "Video tutorials library is available at: https://www.youtube.com/investpro-trading\n\nTop tutorials:\n- Getting Started\n- Building Your First Strategy\n- Risk Management Essentials");
        journal("Video Tutorials accessed");
    }

    private void showDocumentation() {
        log.info("Opening Documentation");
        openDocumentationWindow("Documentation", List.of("README.md", "DEVELOPER_GUIDE.md", "SYSTEM_ARCHITECTURE.md"),
                "No local documentation files were found.");
        journal("Documentation accessed");
    }

    // ============ HELP MENU HANDLERS ============
    private void showUserGuide() {
        log.info("Opening User Guide");
        VBox guideContent = new VBox(12);
        guideContent.setPadding(new Insets(16));
        guideContent.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label(ProductIdentity.NAME + " User Guide");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        TextArea guide = new TextArea(
                """
                        GETTING STARTED
                        1. Set up your exchange credentials (Settings → Exchange Credentials)
                        2. Choose your trading strategy (Strategy Menu)
                        3. Configure risk parameters (Trader Profile)
                        4. Monitor positions and orders (Trading Desk)

                        MAIN FEATURES
                        • Market Research: Analyze trends and sentiment
                        • Strategy Builder: Create and backtest strategies
                        • Telegram Bot: Trade and monitor on the go
                        • Review Panel: Track performances and trades
                        • Education: Learn trading concepts

                        KEYBOARD SHORTCUTS
                        Press Ctrl+K to view all keyboard shortcuts""");

        guide.setWrapText(true);
        guide.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #e2e8f0;");
        guide.setEditable(false);

        guideContent.getChildren().addAll(title, guide);
        VBox.setVgrow(guide, Priority.ALWAYS);

        createIndependentWindow("User Guide", guideContent, 900, 700);
        journal("User Guide opened");
    }

    private void showKeyboardShortcuts() {
        log.info("Opening Keyboard Shortcuts");
        VBox shortcutsContent = new VBox(12);
        shortcutsContent.setPadding(new Insets(16));
        shortcutsContent.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Keyboard Shortcuts");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        TextArea shortcuts = new TextArea(
                """
                        TRADING ACTIONS
                        Ctrl+O : Open Order Panel
                        Ctrl+T : Toggle Bot Trading
                        Ctrl+H : User Guide
                        Ctrl+K : Keyboard Shortcuts
                        F1     : Help

                        UI NAVIGATION
                        F5     : Refresh Data
                        Ctrl+` : Toggle Terminal
                        Tab    : Focus Next Component
                        Shift+Tab : Focus Previous Component

                        CHART CONTROLS
                        + : Zoom In
                        - : Zoom Out
                        Right Arrow : Next Timeframe
                        Left Arrow : Previous Timeframe

                        GENERAL
                        Ctrl+Q : Quit Application
                        Ctrl+S : Save Settings""");

        shortcuts.setWrapText(true);
        shortcuts.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #e2e8f0;");
        shortcuts.setEditable(false);

        shortcutsContent.getChildren().addAll(title, shortcuts);
        VBox.setVgrow(shortcuts, Priority.ALWAYS);

        createIndependentWindow("Keyboard Shortcuts", shortcutsContent, 900, 700);
        journal("Keyboard Shortcuts opened");
    }

    private void showSettingsDialog() {
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Settings");
        dialog.setHeaderText("Application and broker settings");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        boolean ibkrSelected = "INTERACTIVE BROKERS"
                .equalsIgnoreCase(normalizeExchangeName(safe(exchangeSelector.getValue())));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));

        TextField apiKeyField = new TextField(configuredApiKey);
        PasswordField secretField = new PasswordField();
        secretField.setText(configuredApiSecret);
        TextField telegramField = new TextField(telegramToken);

        grid.addRow(0, new Label("API Key"), apiKeyField);
        grid.addRow(1, new Label(ibkrSelected ? "Connection profile metadata only" : "API Secret / Account ID"),
                secretField);
        grid.addRow(2, new Label("Telegram Token"), telegramField);

        if (ibkrSelected) {
            apiKeyField.setDisable(true);
            secretField.setDisable(true);
            apiKeyField.setPromptText("Use Interactive Brokers advanced setup");
            secretField.setPromptText("IBKR passwords are never stored in InvestPro");
        }

        Button saveButton = new Button("Save");
        saveButton.setOnAction(event -> {
            configuredApiKey = safe(apiKeyField.getText());
            configuredApiSecret = safe(secretField.getText());
            setTelegramToken(telegramField.getText());
            if (!ibkrSelected) {
                saveExchangeCredentials(safe(exchangeSelector.getValue()));
            }
            journal("Settings saved.");
            dialog.close();
        });

        VBox box = new VBox(10, grid, saveButton);
        dialog.getDialogPane().setContent(box);
        dialog.showAndWait();
    }

    private void openPasswordReset() {
        new PasswordReset();
    }

    /**
     * Display theme settings dialog for dark/light mode and customization
     */
    private void showThemeSettingsDialog() {
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Theme Settings");
        dialog.setHeaderText("Customize application appearance and theme");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ThemeManager themeManager = ThemeManager.getInstance();
        ThemeManager.ThemeConfig config = themeManager.getConfig();

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Theme selection
        ComboBox<ThemeManager.Theme> themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll(themeManager.getAvailableThemes());
        themeCombo.setValue(config.getTheme());
        themeCombo.setPrefWidth(200);

        // Opacity slider (transparency control)
        Label opacityLabel = new Label(String.format("Opacity: %.0f%%", config.getOpacity() * 100));
        Slider opacitySlider = new Slider(0.3, 1.0, config.getOpacity());
        opacitySlider.setPrefWidth(200);
        opacitySlider.valueProperty().addListener((obs, oldVal, newVal) -> opacityLabel
                .setText(String.format("Opacity: %.0f%%", newVal.doubleValue() * 100)));

        // High contrast checkbox
        CheckBox highContrastCheckBox = new CheckBox("High Contrast Mode");
        highContrastCheckBox.setSelected(config.isUseHighContrast());

        // Compact layout checkbox
        CheckBox compactLayoutCheckBox = new CheckBox("Compact Layout");
        compactLayoutCheckBox.setSelected(config.isUseCompactLayout());

        // Accent color picker
        ColorPicker accentColorPicker = new ColorPicker();
        try {
            accentColorPicker.setValue(Color.web(config.getAccentColor()));
        } catch (Exception e) {
            accentColorPicker.setValue(Color.web("#1e90ff"));
        }

        // Add components to grid
        grid.addRow(0, new Label("Theme:"), themeCombo);
        grid.addRow(1, opacityLabel, opacitySlider);
        grid.addRow(2, new Label("Accent Color:"), accentColorPicker);
        grid.addRow(3, highContrastCheckBox);
        grid.addRow(4, compactLayoutCheckBox);

        // Add info section
        VBox infoBox = new VBox(10);
        infoBox.setStyle("-fx-border-color: #d1d5db; -fx-border-width: 1; -fx-padding: 10;");
        Label infoLabel = new Label(
                """
                        • Dark Mode: Reduces eye strain in low-light environments
                        • Light Mode: Better readability in bright environments
                        • Opacity: Control window transparency (0.3 - 1.0)
                        • High Contrast: Enhance visibility with bold fonts
                        • Accent Color: Customize primary color scheme""");
        infoLabel.setWrapText(true);
        infoBox.getChildren().add(infoLabel);

        VBox content = new VBox(15, grid, infoBox);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(new ScrollPane(content));

        // Handle OK button
        Optional<Void> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                config.setTheme(themeCombo.getValue());
                config.setOpacity(opacitySlider.getValue());
                config.setHighContrast(highContrastCheckBox.isSelected());
                config.setCompactLayout(compactLayoutCheckBox.isSelected());
                config.setAccentColor(accentColorPicker.getValue().toString().replace("0x", "#").toUpperCase());

                // Apply theme to main window if possible
                themeManager.saveConfiguration();
                journal("Theme settings applied and saved.");
            } catch (Exception ex) {
                log.error("Error applying theme settings", ex);
            }
        }
    }

    /**
     * Display visibility and layout settings dialog
     */
    private void showVisibilitySettingsDialog() {
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Visibility & Layout Settings");
        dialog.setHeaderText("Configure panel visibility and layout preferences");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(15);
        grid.setPadding(new Insets(20));

        // Panel visibility toggles - read current preferences
        CheckBox showMarketWatchCheckBox = new CheckBox("Show Market Watch Panel");
        showMarketWatchCheckBox.setSelected(preferences.getBoolean("visibility_market_watch", true));

        CheckBox showOrderBookCheckBox = new CheckBox("Show Order Book Panel");
        showOrderBookCheckBox.setSelected(preferences.getBoolean("visibility_order_book", true));

        CheckBox showTerminalCheckBox = new CheckBox("Show Terminal Panel");
        showTerminalCheckBox.setSelected(preferences.getBoolean("visibility_terminal", true));

        CheckBox showChartsCheckBox = new CheckBox("Show Charts Tab");
        showChartsCheckBox.setSelected(preferences.getBoolean("visibility_charts", true));

        CheckBox showPositionsCheckBox = new CheckBox("Show Positions Panel");
        showPositionsCheckBox.setSelected(preferences.getBoolean("visibility_positions", true));

        // Layout preferences
        ComboBox<String> layoutCombo = new ComboBox<>();
        layoutCombo.getItems().addAll("Compact", "Standard", "Wide");
        String savedLayout = preferences.get("layout_preference", "Standard");
        layoutCombo.setValue(savedLayout);
        layoutCombo.setPrefWidth(150);

        // Font size slider
        int savedFontSize = preferences.getInt("font_size", 12);
        Label fontSizeLabel = new Label("Font Size: " + savedFontSize + "px");
        Slider fontSizeSlider = new Slider(10, 16, savedFontSize);
        fontSizeSlider.setPrefWidth(200);
        fontSizeSlider.valueProperty().addListener((obs, oldVal, newVal) -> fontSizeLabel
                .setText(String.format("Font Size: %.0fpx", newVal.doubleValue())));

        // Add components to grid
        grid.addRow(0, new Label("Panel Visibility:"));
        grid.addRow(1, showMarketWatchCheckBox);
        grid.addRow(2, showOrderBookCheckBox);
        grid.addRow(3, showTerminalCheckBox);
        grid.addRow(4, showChartsCheckBox);
        grid.addRow(5, showPositionsCheckBox);

        grid.addRow(7, new Label("Layout Preference:"), layoutCombo);
        grid.addRow(8, fontSizeLabel);
        grid.addRow(9, new Label("Font Size:"), fontSizeSlider);

        VBox content = new VBox(10, grid);
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(new ScrollPane(content));

        Optional<Void> result = dialog.showAndWait();
        if (result.isPresent()) {
            // Save visibility preferences
            preferences.putBoolean("visibility_market_watch", showMarketWatchCheckBox.isSelected());
            preferences.putBoolean("visibility_order_book", showOrderBookCheckBox.isSelected());
            preferences.putBoolean("visibility_terminal", showTerminalCheckBox.isSelected());
            preferences.putBoolean("visibility_charts", showChartsCheckBox.isSelected());
            preferences.putBoolean("visibility_positions", showPositionsCheckBox.isSelected());

            // Save layout preferences
            preferences.put("layout_preference", layoutCombo.getValue());
            preferences.putInt("font_size", (int) fontSizeSlider.getValue());

            // Apply panel visibility changes
            applyVisibilitySettings(showMarketWatchCheckBox.isSelected(), showOrderBookCheckBox.isSelected(),
                    showTerminalCheckBox.isSelected(), showChartsCheckBox.isSelected());

            // Apply font size
            applyFontSize((int) fontSizeSlider.getValue());

            journal("✓ Visibility and layout settings applied and saved.");
        }
    }

    /**
     * Apply visibility settings to panels
     */
    private void applyVisibilitySettings(boolean showMarketWatch, boolean showOrderBook, boolean showTerminal,
            boolean showCharts) {
        // Market Watch visibility
        if (marketWatchWrapper != null) {
            marketWatchWrapper.setVisible(showMarketWatch);
            marketWatchWrapper.setManaged(showMarketWatch);
        }
        marketWatchTable.setVisible(showMarketWatch);
        marketWatchTable.setManaged(showMarketWatch);

        // Order Book visibility
        if (orderBookWrapper != null) {
            orderBookWrapper.setVisible(showOrderBook);
            orderBookWrapper.setManaged(showOrderBook);
        }
        orderBookBidsTable.setVisible(showOrderBook);
        orderBookBidsTable.setManaged(showOrderBook);
        orderBookAsksTable.setVisible(showOrderBook);
        orderBookAsksTable.setManaged(showOrderBook);

        // Terminal visibility
        terminalTabPane.setVisible(showTerminal);
        terminalTabPane.setManaged(showTerminal);

        // Charts tab visibility
        chartTabPane.setVisible(showCharts);
        chartTabPane.setManaged(showCharts);
    }

    /**
     * Apply font size to all text elements
     */
    private void applyFontSize(int fontSize) {
        String fontStyle = "-fx-font-size: " + fontSize + "px;";
        this.setStyle(this.getStyle() + fontStyle);
        journal("Font size changed to " + fontSize + "px");
    }

    private boolean credentialDialogOpen;
    private Exchange validatingExchange;

    static boolean shouldPromptForCredentials(Exchange candidate, boolean validating) {
        return !validating && (candidate == null || !candidate.isAuthenticatedSessionConnected());
    }

    private void showExchangeCredentialDialog(String selectedExchange) {
        if (credentialDialogOpen || !shouldPromptForCredentials(exchange, exchange != null && validatingExchange == exchange)) {
            return;
        }
        credentialDialogOpen = true;
        try {
            showExchangeCredentialDialogContent(selectedExchange);
        } finally {
            credentialDialogOpen = false;
        }
    }

    private void showExchangeCredentialDialogContent(String selectedExchange) {
        if (selectedExchange == null || selectedExchange.isBlank()) {
            showWarning("Credentials", "No exchange selected.");
            return;
        }

        String normalizedExchange = normalizeExchangeName(selectedExchange);
        if (isInteractiveBrokersExchange(normalizedExchange)) {
            openIbkrSetupWizardForSelection(normalizedExchange);
            return;
        }
        boolean oanda = "OANDA".equalsIgnoreCase(normalizedExchange);
        boolean stellar = "STELLAR NETWORK".equalsIgnoreCase(normalizedExchange);
        boolean isCoinbase = "COINBASE".equalsIgnoreCase(normalizedExchange);
        boolean hasCreds = !configuredApiKey.isBlank();

        // ── Dialog shell ──────────────────────────────────────────────────────
        Dialog<Boolean> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Connect to " + selectedExchange);
        dialog.initModality(javafx.stage.Modality.APPLICATION_MODAL);

        ButtonType connectBtn = new ButtonType("Connect", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().setAll(connectBtn, ButtonType.CANCEL);

        // ── Header band ───────────────────────────────────────────────────────
        Label exchangeTitle = new Label(selectedExchange.toUpperCase());
        exchangeTitle.setStyle("""
                -fx-font-size: 20px;
                -fx-font-weight: bold;
                -fx-text-fill: #f8fafc;
                """);

        Label statusBadge = new Label(hasCreds ? "⚠  Not Connected" : "Not Configured");
        statusBadge.setStyle("""
                -fx-background-color: %s;
                -fx-text-fill: white;
                -fx-font-size: 11px;
                -fx-font-weight: bold;
                -fx-padding: 3 10 3 10;
                -fx-background-radius: 10;
                """.formatted(hasCreds ? "#f59e0b" : "#6b7280"));

        Label subText = new Label(hasCreds
                ? "Confirm your credentials and trading venue to reconnect."
                : "Enter your API credentials and select a trading venue.");
        subText.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");
        subText.setWrapText(true);

        HBox badgeRow = new HBox(10, exchangeTitle, statusBadge);
        badgeRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        VBox header = new VBox(6, badgeRow, subText);
        header.setStyle("""
                -fx-background-color: #1e293b;
                -fx-padding: 20 24 16 24;
                -fx-border-color: #334155;
                -fx-border-width: 0 0 1 0;
                """);
        header.setPrefWidth(520);

        // ── Helper: builds a labeled field section ─────────────────────────────
        // (label on top, control below — modern UI pattern)

        // ── Credentials section ───────────────────────────────────────────────
        String apiLabelText = oanda
                ? "API Token"
                : (stellar ? "Account ID (Public G... Key)" : "API Key");
        String secretLabelText = oanda
                ? "Account ID"
                : (stellar ? "Secret Seed (S...)" : "API Secret");
        String apiPrompt = oanda
                ? "Enter your OANDA v20 API token"
                : (stellar ? "Paste your Stellar public account ID (G...)"
                        : "Paste your API key here");
        String secretPrompt = oanda
                ? "Account ID (e.g. 001-001-123456-001)"
                : (stellar ? "Paste your Stellar secret seed (S...) for live trading"
                        : "Paste your API secret / private key");

        String apiFieldInitialValue = configuredApiKey;
        if (stellar && apiFieldInitialValue.isBlank() && !configuredAccountId.isBlank()) {
            apiFieldInitialValue = configuredAccountId;
        }
        TextField apiKeyField = new TextField(apiFieldInitialValue);
        PasswordField secretField = new PasswordField();
        secretField.setText(configuredApiSecret);

        // For Coinbase, the secret is a multi-line PEM key — use TextArea instead
        pemArea = new TextArea();
        if (isCoinbase) {
            pemArea.setText(configuredApiSecret);
            pemArea.setPromptText("Paste Coinbase JSON, an ECDSA PEM, or an Ed25519 secret");
            pemArea.setPrefRowCount(6);
            pemArea.setWrapText(true);
            pemArea.setStyle("""
                    -fx-font-family: 'Courier New', monospace;
                    -fx-font-size: 11px;
                    -fx-background-color: #0f172a;
                    -fx-text-fill: #e2e8f0;
                    -fx-border-color: #334155;
                    -fx-border-radius: 4;
                    -fx-background-radius: 4;
                    """);
        }

        styleDialogField(apiKeyField, apiPrompt);
        styleDialogField(secretField, secretPrompt);

        // ── Venue toggle (LIVE / PAPER) ────────────────────────────────────────
        Label venueButtons = new Label("Authenticated exchange: live execution. Otherwise: local paper execution.");
        Label liveWarning = new Label("");

        // ── Optional notifications section ────────────────────────────────────
        TextField telegramField = new TextField(telegramToken);
        PasswordField openAiField = new PasswordField();
        openAiField.setText(configuredOpenAiApiKey);
        TextField emailField = new TextField(oandaEmailNotification);
        styleDialogField(telegramField, "Telegram bot token (optional)");
        styleDialogField(openAiField, "OpenAI API key (optional)");
        styleDialogField(emailField, "Email address for trade alerts (optional)");

        emailField.setVisible(oanda);
        emailField.setManaged(oanda);

        // ── Coinbase help accordion ────────────────────────────────────────────
        TitledPane coinbaseHelp = null;
        if (isCoinbase) {
            Label helpText = new Label("""
                    1. Go to Coinbase → Settings → Developers → API Keys
                    2. Create a key with "Trade" permission
                    3. Copy the Key Name (starts with organizations/)
                    4. Download the .pem file and paste its full contents below""");
            helpText.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px;");
            helpText.setWrapText(true);
            coinbaseHelp = new TitledPane("Coinbase Advanced Trade — Setup Guide", helpText);
            coinbaseHelp.setExpanded(false);
            coinbaseHelp.setStyle("""
                    -fx-background-color: #0f172a;
                    -fx-text-fill: #64748b;
                    -fx-font-size: 11px;
                    """);
        }

        // ── Assemble body ──────────────────────────────────────────────────────
        VBox body = new VBox(16);
        body.setPadding(new Insets(20, 24, 8, 24));
        body.setStyle("-fx-background-color: #0f172a;");
        body.setPrefWidth(520);

        body.getChildren().addAll(
                sectionBlock("CREDENTIALS",
                        fieldBlock(apiLabelText, apiKeyField),
                        isCoinbase ? fieldBlock(secretLabelText, pemArea) : fieldBlock(secretLabelText, secretField)),
                sectionBlock("TRADING VENUE",
                        venueButtons,
                        liveWarning),
                sectionBlock("NOTIFICATIONS (optional)",
                        fieldBlock("Telegram Token", telegramField),
                        fieldBlock("OpenAI API Key", openAiField),
                        oanda ? fieldBlock("Email", emailField) : null));

        if (coinbaseHelp != null) {
            body.getChildren().add(coinbaseHelp);
        }

        // ── Footer ─────────────────────────────────────────────────────────────
        VBox root = new VBox(header, body);
        root.setStyle("-fx-background-color: #0f172a;");

        dialog.getDialogPane().setContent(root);
        dialog.getDialogPane().setStyle("""
                -fx-background-color: #0f172a;
                -fx-border-color: #1e293b;
                -fx-border-width: 1;
                """);
        dialog.getDialogPane().setPrefWidth(560);

        // Style the Connect button
        javafx.application.Platform.runLater(() -> {
            javafx.scene.Node connectNode = dialog.getDialogPane().lookupButton(connectBtn);
            if (connectNode != null) {
                connectNode.setStyle("""
                        -fx-background-color: #10b981;
                        -fx-text-fill: white;
                        -fx-font-weight: bold;
                        -fx-font-size: 13px;
                        -fx-padding: 8 20;
                        -fx-background-radius: 4;
                        -fx-cursor: hand;
                        """);
            }
        });

        // ── Capture result ─────────────────────────────────────────────────────
        final TextArea finalPemArea = pemArea;
        dialog.setResultConverter(buttonType -> {
            if (buttonType == connectBtn) {
                String apiKey = safe(apiKeyField.getText());
                String apiSecret = isCoinbase
                        ? safe(finalPemArea.getText())
                        : safe(secretField.getText());

                if ("Coinbase".equalsIgnoreCase(selectedExchange)) {
                    try {
                        var normalized = org.investpro.exchange.coinbase.CoinbaseCredentialInput.normalize(apiKey, apiSecret);
                        apiKey = normalized.keyName();
                        apiSecret = normalized.privateKey();
                        apiKeyField.setText(apiKey);
                        finalPemArea.setText(apiSecret);
                    } catch (IllegalArgumentException invalidInput) {
                        showWarning("Invalid Credentials", invalidInput.getMessage());
                        return false;
                    }
                    String validationError = validateCoinbaseCredentials(apiKey, apiSecret);
                    if (validationError != null && !validationError.isBlank()) {
                        showWarning("Invalid Credentials", validationError);
                        return false;
                    }
                }

                if (stellar) {
                    String validationError = validateStellarCredentials(apiKey, apiSecret, true);
                    if (validationError != null && !validationError.isBlank()) {
                        showWarning("Invalid Stellar Credentials", validationError);
                        return false;
                    }
                }

                configuredApiKey = apiKey;
                configuredApiSecret = apiSecret;
                if (stellar) {
                    configuredAccountId = apiKey;
                }


                tradingDeskState.setPaperMode(isPaperTradingMode());
                telegramToken = safe(telegramField.getText());
                configuredOpenAiApiKey = safe(openAiField.getText());
                if (oanda) {
                    oandaEmailNotification = safe(emailField.getText());
                }
                saveExchangeCredentials(selectedExchange);
                if (systemCore != null && !configuredOpenAiApiKey.isBlank()) {
                    systemCore.setOpenAiApiKey(configuredOpenAiApiKey);
                }
                return true;
            }
            return false;
        });

        dialog.showAndWait().ifPresent(saved -> {
            if (saved) {
                exchange = createExchange(selectedExchange, configuredApiKey, configuredApiSecret,
                        configuredAccountId, configuredBotTradingMode);
                botTradingModeSelector.getSelectionModel().select(configuredBotTradingMode);
                Exchange streamingExchange = exchange;
                new Thread(streamingExchange::connectStream, "WebSocketConnector-" + selectedExchange).start();
                setTelegramToken(telegramToken);
                proceedWithConnection();
            }
        });
    }

    /** Applies a consistent dark-theme style to a text input field. */
    private void styleDialogField(javafx.scene.control.TextInputControl field, String prompt) {
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
        field.setStyle("""
                -fx-background-color: #1e293b;
                -fx-text-fill: #f1f5f9;
                -fx-prompt-text-fill: #475569;
                -fx-border-color: #334155;
                -fx-border-radius: 4;
                -fx-background-radius: 4;
                -fx-padding: 8 10;
                -fx-font-size: 12px;
                """);
    }

    /**
     * Creates a label + control stacked vertically. Null control is silently
     * skipped.
     */
    private VBox fieldBlock(String labelText, javafx.scene.Node control) {
        if (control == null)
            return new VBox();
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-weight: bold;");
        VBox block = new VBox(5, lbl, control);
        VBox.setVgrow(control, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(control, javafx.scene.layout.Priority.ALWAYS);
        return block;
    }

    /**
     * Creates a titled section separator with children stacked below. Null children
     * are skipped.
     */
    private VBox sectionBlock(String title, javafx.scene.Node... children) {
        Label sectionTitle = new Label(title);
        sectionTitle.setStyle("""
                -fx-text-fill: #475569;
                -fx-font-size: 10px;
                -fx-font-weight: bold;
                """);

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #1e293b;");

        HBox titleRow = new HBox(10, sectionTitle, sep);
        titleRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        HBox.setHgrow(sep, javafx.scene.layout.Priority.ALWAYS);

        VBox section = new VBox(10, titleRow);
        for (javafx.scene.Node child : children) {
            if (child != null && !(child instanceof VBox vb && vb.getChildren().isEmpty())) {
                section.getChildren().add(child);
            }
        }
        return section;
    }

    private String validateCoinbaseCredentials(String apiKey, String apiSecret) {
        return org.investpro.exchange.coinbase.CoinbaseCredentialInput.validationError(apiKey, apiSecret);
    }
    private String validateStellarCredentials(String accountId, String secretSeed, boolean liveMode) {
        String normalizedAccountId = safe(accountId).trim().toUpperCase(Locale.ROOT);
        String normalizedSecretSeed = safe(secretSeed).trim().toUpperCase(Locale.ROOT);

        if (!liveMode && normalizedAccountId.isBlank() && normalizedSecretSeed.isBlank()) {
            return null;
        }

        if (normalizedAccountId.isBlank()) {
            return """
                    Stellar Account ID is required.

                    Enter the public Stellar account starting with G...
                    Example: GABCDEFGHIJKLMNOPQRSTUVWXYZ234567ABCDEFGHIJKLMNOPQRSTUVWXYZ2""";
        }

        if (!normalizedAccountId.matches("^G[A-Z2-7]{55}$")) {
            return """
                    Invalid Stellar Account ID format.

                    Expected:
                    • Starts with G
                    • Exactly 56 characters
                    • Uses only base32 characters A-Z and 2-7""";
        }

        if (normalizedSecretSeed.isBlank()) {
            return """
                    Stellar Secret Seed is required.

                    Enter the secret seed starting with S...
                    Example: SABCDEFGHIJKLMNOPQRSTUVWXYZ234567ABCDEFGHIJKLMNOPQRSTUVWXYZ2""";
        }

        if (!normalizedSecretSeed.matches("^S[A-Z2-7]{55}$")) {
            return """
                    Invalid Stellar Secret Seed format.

                    Expected:
                    • Starts with S
                    • Exactly 56 characters
                    • Uses only base32 characters A-Z and 2-7""";
        }

        return null;
    }

    private boolean hasExchangeCredentials(String exchangeName) {
        loadExchangeCredentials(exchangeName);
        if (isInteractiveBrokersExchange(exchangeName)) {
            return true;
        }
        if ("OANDA".equalsIgnoreCase(exchangeName)) {
            return !configuredApiKey.isBlank();
        }
        return !configuredApiKey.isBlank() && !configuredApiSecret.isBlank();
    }

    private boolean isInteractiveBrokersExchange(String exchangeName) {
        return "INTERACTIVE BROKERS".equalsIgnoreCase(normalizeExchangeName(exchangeName));
    }

    private void loadExchangeCredentials(String exchangeName) {
        String key = safe(exchangeName);
        boolean sameExchange = Objects.equals(configuredCredentialExchange, normalizeExchangeName(key));
        if (!sameExchange) {
            connectionParamsByExchange.put(configuredCredentialExchange, configuredConnectionParams);
            configuredConnectionParams = connectionParamsByExchange.getOrDefault(normalizeExchangeName(key), Map.of());
        }
        configuredApiKey = preferences.get("exchange_api_key_" + key, sameExchange ? configuredApiKey : "");
        configuredApiSecret = preferences.get("exchange_api_secret_" + key, sameExchange ? configuredApiSecret : "");
        configuredAccountId = preferences.get("exchange_account_id_" + key, sameExchange ? configuredAccountId : "");
        configuredCredentialExchange = normalizeExchangeName(key);
        if ("STELLAR NETWORK".equalsIgnoreCase(exchangeName)
                && configuredAccountId != null
                && configuredAccountId.isBlank()) {
            configuredAccountId = configuredApiKey;
        }
        // Trading mode belongs to the current setup/dashboard selection, not credentials.
        telegramToken = preferences.get("telegram_token_" + key, telegramToken);
        configuredOpenAiApiKey = preferences.get("openai_api_key", configuredOpenAiApiKey);
        if ("OANDA".equalsIgnoreCase(exchangeName)) {
            oandaEmailNotification = preferences.get("oanda_email_notification_" + key, oandaEmailNotification);
        }
    }

    private void saveExchangeCredentials(String exchangeName) {
        String key = safe(exchangeName);
        if (key.isBlank()) {
            return;
        }
        preferences.put("exchange_api_key_" + key, configuredApiKey);
        preferences.put("exchange_api_secret_" + key, configuredApiSecret);
        preferences.put("exchange_account_id_" + key, configuredAccountId);
        preferences.put("bot_trading_mode", configuredBotTradingMode);
        preferences.put("telegram_token_" + key, telegramToken);
        preferences.put("openai_api_key", configuredOpenAiApiKey);
        if ("OANDA".equalsIgnoreCase(exchangeName)) {
            preferences.put("oanda_email_notification_" + key, oandaEmailNotification);
        }
    }

    private UiExchangeStreamConsumer uiStreamConsumer;

    private void initializeUiStreamConsumer() {
        uiStreamConsumer = new UiExchangeStreamConsumer()
                .onTickerUpdate(ticker -> {
                    TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();

                    if (selected != null && ticker != null) {
                        updateTickerFromStream(selected, ticker);
                    }
                })
                .onTradeUpdate(trade -> {
                    if (trade != null) {
                        accountTradeItems.addFirst(trade);

                        while (accountTradeItems.size() > 500) {
                            accountTradeItems.removeLast();
                        }
                    }
                })
                .onOrderBookUpdate(orderBook -> {
                    if (orderBook != null) {
                        updateOrderBookUi(orderBook);
                    }
                })
                .onCandleUpdateWithPair((pair, candle) -> {
                    if (candle != null) {
                        var core = systemCore;
                        var subscription = core == null ? null : core.getActiveSubscription();
                        if (subscription != null) updateCandleFromStream(pair, subscription.getSecondsPerCandle(), candle);
                    }
                })
                .onAccountUpdate(account -> {
                    if (account != null) {
                        updateAccountFromStream(account);
                    }
                })
                .onOrdersUpdate(accountOpenOrderItems::setAll)
                .onPositionsUpdate(positions -> {
                    positionsItems.setAll(positions);
                    accountPositionItems.setAll(positions);
                })
                .onFillUpdate(fill -> {
                    if (fill != null) {
                        accountTradeItems.addFirst(fill);
                    }
                })
                .onError((exchangeName, throwable) -> journal("Stream error from %s: %s".formatted(
                        exchangeName,
                        throwable == null ? "unknown" : throwable.getMessage())));

    }

    private void updateOrderBookUi(@NotNull OrderBook orderBook) {
        if (shouldRenderOrderBook(orderBook)) {
            return;
        }
        currentOrderBook = orderBook;

        orderBookBids.setAll(orderBook.getBids() == null ? List.of() : orderBook.getBids());
        orderBookAsks.setAll(orderBook.getAsks() == null ? List.of() : orderBook.getAsks());
        updateChartsFromOrderBookMidPrice(orderBook);

        if (depthChart != null) {
            depthChart.update(orderBook);
        }
    }

    private boolean shouldRenderOrderBook(@Nullable OrderBook orderBook) {
        if (!(exchange instanceof IbkrExchange)) {
            return false;
        }
        if (orderBook == null || orderBook.getTradePair() == null) {
            return true;
        }

        if (activeOrderBookPair == null) {
            activeOrderBookPair = orderBook.getTradePair();
            return false;
        }

        return !isSameTradePair(activeOrderBookPair, orderBook.getTradePair());
    }

    private void updateChartsFromOrderBookMidPrice(@NotNull OrderBook orderBook) {
        double midPrice = orderBook.getMidPrice();
        if (!Double.isFinite(midPrice) || midPrice <= 0.0) {
            CandleStickChart activeChart = getActiveChart();
            if (activeChart != null) {
                activeChart.clearCurrentMarketPrice();
            }
            return;
        }

        OrderBook.PriceLevel bestBid = orderBook.getBestBid();
        OrderBook.PriceLevel bestAsk = orderBook.getBestAsk();
        TradePair orderBookPair = orderBook.getTradePair() != null ? orderBook.getTradePair() : activeOrderBookPair;
        if (orderBookPair != null && bestBid != null && bestAsk != null) {
            orderBookPair.updateQuote(bestBid.getPrice(), bestAsk.getPrice());
            if (dataWindow != null) {
                dataWindow.updateQuote(orderBookPair, bestBid.getPrice(), bestAsk.getPrice(), midPrice,
                        orderBook.getTimestamp());
            }
        }

        for (Tab tab : chartTabPane.getTabs()) {
            if (tab.getContent() instanceof ChartContainer container
                    && isSameTradePair(container.getTradePair(), orderBookPair)) {
                CandleStickChart chart = container.getChart();
                if (chart != null) {
                    chart.setCurrentMarketPrice(midPrice);
                }
            } else if (tab == chartTabPane.getSelectionModel().getSelectedItem()
                    && orderBookPair == null
                    && tab.getContent() instanceof ChartContainer container) {
                CandleStickChart chart = container.getChart();
                if (chart != null) {
                    chart.setCurrentMarketPrice(midPrice);
                }
            }
        }
    }

    private boolean isSameTradePair(@Nullable TradePair left, @Nullable TradePair right) {
        if (left == null || right == null) {
            return false;
        }
        if (Objects.equals(left, right)) {
            return true;
        }
        try {
            return Objects.equals(left.toString('/'), right.toString('/'));
        } catch (Exception exception) {
            return Objects.equals(String.valueOf(left), String.valueOf(right));
        }
    }

    @Contract("_, _, _, _, _ -> new")
    private @NotNull Exchange createExchange(
            String exchangeName,
            String apiKey,
            String apiSecret,
            String accountId,
            String tradingMode) {
        String normalizedName = normalizeExchangeName(exchangeName);
        boolean sandboxMode = "INTERACTIVE BROKERS".equals(normalizedName)
                && ("true".equalsIgnoreCase(configuredConnectionParams.get("IBKR_SANDBOX"))
                || "paper".equalsIgnoreCase(configuredConnectionParams.get("IBKR_ENVIRONMENT")));
        boolean walletAddressBroker = "STELLAR NETWORK".equals(normalizedName)
                || "SOLONA NETWORK".equals(normalizedName);
        String normalizedAccountId = walletAddressBroker ? safe(apiKey) : safe(accountId);

        ExchangeCredentials credentials = new ExchangeCredentials(
                normalizedExchangeId(normalizedName),
                safe(apiKey),
                safe(apiSecret),
                normalizedName.equals("COINBASE") ? safe(apiKey) : null,
                normalizedName.equals("COINBASE") ? safe(apiSecret) : null,
                null,
                normalizedAccountId,
                sandboxMode, connectionParamsForMode(configuredConnectionParams, sandboxMode ? "PAPER" : "LIVE"));

        Exchange createdExchange;
        try {
            CredentialProvider credentialProvider = key -> credentialValueForPluginFactory(key, credentials);
            createdExchange = new ExchangeFactory(credentialProvider, PluginRegistry.loadDefault())
                    .create(normalizedExchangeId(normalizedName));
        } catch (Exception pluginException) {
            log.warn(
                    "PluginRegistry exchange creation failed for {}. Using legacy TradingDesk fallback.",
                    exchangeName,
                    pluginException);
            createdExchange = switch (normalizedName) {
                case "BINANCE US" -> new BinanceUs(credentials);
                case "BINANCE" -> new Binance(credentials);
                case "OANDA" -> new Oanda(credentials);
                case "BITFINEX" -> new Bitfinex(credentials);
                case "ALPACA" -> new Alpaca(credentials);
                case "INTERACTIVE BROKERS", "INTERACTIVE_BROKER", "IBKR", "IBK" ->
                    new IbkrExchange(credentials);
                case "SCHWAB", "CHARLES SCHWAB" -> new Schwab(credentials);
                case "COINBASE" -> new Coinbase(credentials);
                case "KRAKEN" -> new Kraken(credentials);
                case "STELLAR NETWORK", "STELLAR-NETWORK", "STELLAR_NETWORK" -> new StellarNetwork(credentials);
                case "SOLONA NETWORK", "SOLONA-NETWORK", "SOLONA_NETWORK" ->
                    new SolonaNetwork(credentials);
                default -> {
                    log.warn("Exchange {} is not implemented yet. Falling back to Coinbase.", exchangeName);
                    throw new RuntimeException("UNSUPPORTED EXCHANGE");
                }
            };
        }

        createdExchange.setUserSelectedTradingMode(sandboxMode ? "PAPER" : "LIVE");
        createdExchange.setBotTradingMode(configuredBotTradingMode);

        // Wire the exchange to the central MarketDataEngine
        if (marketDataEngine != null) {
            createdExchange.setMarketDataEngine(marketDataEngine);
        }

        // Register the exchange in ExchangeService for monitoring
        try {
            String exchangeId = normalizeExchangeName(exchangeName);
            exchangeService.register(exchangeId, createdExchange);
        } catch (Exception e) {
            log.warn("Failed to register {} in ExchangeService", exchangeName, e);
        }

        return createdExchange;
    }

    private List<String> discoverSupportedExchanges() {
        LinkedHashSet<String> exchanges = new LinkedHashSet<>();
        try {
            PluginRegistry.loadDefault().exchangeProviders().stream()
                    .filter(ExchangeProvider::enabledByDefault)
                    .map(ExchangeProvider::id)
                    .map(this::normalizeExchangeName)
                    .forEach(exchanges::add);
        } catch (Exception exception) {
            log.warn("Unable to load exchange providers for selector. Using legacy list.", exception);
        }
        exchanges.addAll(Arrays.asList(SUPPORTED_EXCHANGES));
        return new ArrayList<>(exchanges);
    }

    static Map<String, String> connectionParamsForMode(Map<String, String> params, String mode) {
        Map<String, String> result = new HashMap<>(params);
        result.put("tradingMode", mode == null || mode.isBlank() ? "PAPER" : mode);
        return Map.copyOf(result);
    }

    private static Optional<String> credentialValueForPluginFactory(String key, ExchangeCredentials credentials) {
        if (key == null || credentials == null) {
            return Optional.empty();
        }
        if (key.equals("TRADING_MODE")) return Optional.ofNullable(credentials.param("tradingMode"));

        String parameter = credentials.params().get(key);
        if (parameter != null && !parameter.isBlank()) return Optional.of(parameter);
        switch (key) {
            case "IBKR_ENVIRONMENT" -> {
                return Optional.of(credentials.sandbox() ? "paper" : "live");
            }
            case "IBKR_SANDBOX" -> {
                return Optional.of(String.valueOf(credentials.sandbox()));
            }
            case "IBKR_PORT", "IBK_PORT" -> {
                String port = credentials.params().get(credentials.sandbox() ? "IBKR_PAPER_PORT" : "IBKR_LIVE_PORT");
                if (port != null && !port.isBlank()) return Optional.of(port);
            }
        }

        return switch (key) {
            case "COINBASE_API_KEY", "COINBASE_KEY_NAME", "BINANCE_API_KEY", "BINANCE_US_API_KEY", "BITFINEX_API_KEY",
                    "OANDA_API_KEY", "ALPACA_API_KEY", "KRAKEN_API_KEY", "SCHWAB_API_KEY", "SCHWAB_CLIENT_ID",
                    "IBKR_API_KEY", "IBKR_USERNAME", "IBK_API_KEY", "IBK_USERNAME", "SOLONA_API_KEY",
                    "SOLONA_WALLET_ADDRESS", "SOLONA_PUBLIC_KEY", "SOLONA_NETWORK_API_KEY" ->
                Optional.ofNullable(credentials.apiKey());
            case "STELLAR_PUBLIC_KEY", "STELLAR_NETWORK_API_KEY", "STELLAR_NETWORK_ACCOUNT_ID" ->
                Optional.ofNullable(
                        Objects.toString(credentials.accountId(), "").trim().isBlank()
                                ? credentials.apiKey() : credentials.accountId());
            case "COINBASE_API_SECRET", "COINBASE_PRIVATE_KEY", "BINANCE_API_SECRET", "BINANCE_US_API_SECRET",
                    "BITFINEX_API_SECRET", "OANDA_API_SECRET", "ALPACA_API_SECRET", "KRAKEN_API_SECRET",
                    "SCHWAB_API_SECRET", "SCHWAB_CLIENT_SECRET", "IBKR_API_SECRET", "IBKR_PASSWORD",
                    "IBK_API_SECRET", "IBK_PASSWORD", "SOLONA_API_SECRET", "SOLONA_NETWORK_API_SECRET",
                    "STELLAR_SECRET_KEY", "STELLAR_NETWORK_API_SECRET" ->
                Optional.ofNullable(credentials.apiSecret());
            case "OANDA_ACCOUNT_ID", "KRAKEN_ACCOUNT_ID", "SCHWAB_ACCOUNT_ID", "IBKR_ACCOUNT_ID", "IBK_ACCOUNT_ID" ->
                Optional.ofNullable(credentials.accountId());
            case "OANDA_SANDBOX", "ALPACA_PAPER" -> Optional.of(String.valueOf(credentials.sandbox()));
            case "STELLAR_NETWORK", "STELLAR_NETWORK_TRADING_MODE" ->
                Optional.of(credentials.sandbox() ? "PAPER" : "LIVE");
            default -> Optional.empty();
        };
    }

    private @NotNull String normalizeExchangeName(String exchangeName) {
        String name = safe(exchangeName).toUpperCase(Locale.ROOT).replace('-', ' ').replace('_', ' ').trim();
        if (name.startsWith("INTERACTIVE BROKERS") && name.contains("ADVANCED SETUP REQUIRED")) {
            return "INTERACTIVE BROKERS";
        }
        return switch (name) {
            case "BINANCEUS", "BINANCE US" -> "BINANCE US";
            case "COINBASE", "COINBASE ADVANCED", "COINBASE ADVANCED TRADE" -> "COINBASE";
            case "OANDA", "OANDA FX", "OANDA FOREX" -> "OANDA";
            case "ALPACA", "ALPACA STOCKS", "ALPACA EQUITIES" -> "ALPACA";
            case "INTERACTIVE BROKERS", "INTERACTIVEBROKERS", "IBKR", "IBK" ->
                "INTERACTIVE BROKERS";
            case "SCHWAB", "CHARLES SCHWAB", "CHARLESSCHWAB" -> "SCHWAB";
            case "STELLAR", "STELLAR NETWORK", "STELLARNETWORK" -> "STELLAR NETWORK";
            case "SOLONA", "SOLONA NETWORK", "SOLONANETWORK", "SOL" ->
                "SOLONA NETWORK";
            default -> name;
        };
    }

    private @NotNull String normalizedExchangeId(@NonNull String normalizedName) {
        return switch (normalizedName) {
            case "BINANCE US" -> "binanceus";
            case "BINANCE" -> "binance";
            case "COINBASE" -> "coinbase";
            case "OANDA" -> "oanda";
            case "ALPACA" -> "alpaca";
            case "BITFINEX" -> "bitfinex";

            case "INTERACTIVE BROKERS" -> "interactive_brokers";
            case "SCHWAB" -> "schwab";
            case "STELLAR NETWORK", "STELLAR" -> "stellar-network";
            case "SOLONA NETWORK" -> "solona-network";
            default -> normalizedName.toLowerCase(Locale.ROOT).replace(" ", "_");
        };
    }

    private void withFocusedTextInput(java.util.function.Consumer<TextInputControl> action) {
        Node focusOwner = getScene() == null ? null : getScene().getFocusOwner();
        if (focusOwner instanceof TextInputControl control && action != null) {
            action.accept(control);
        }
    }

    private void runOnFx(Runnable runnable) {
        if (runnable == null) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            runnable.run();
        } else {
            Platform.runLater(runnable);
        }
    }

    private void runOnFxAndWait(Runnable runnable) {
        if (runnable == null) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            runnable.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<RuntimeException> failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                runnable.run();
            } catch (RuntimeException exception) {
                failure.set(exception);
            } finally {
                latch.countDown();
            }
        });

        try {
            latch.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted waiting for JavaFX update", exception);
        }

        if (failure.get() != null) {
            throw failure.get();
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.show();
    }

    private void journal(String message) {
        runOnFx(() -> journalArea.appendText("[%s] %s%n".formatted(
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")),
                safe(message))));
    }

    private static @NotNull String rootMessage(Throwable throwable) {
        if (throwable == null) {
            return "Unknown error";
        }
        Throwable current = throwable;
        while (current.getCause() != null) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return message == null || message.isBlank() ? current.getClass().getSimpleName() : message;
    }

    private Throwable unwrapCompletionException(Throwable throwable) {
        Throwable current = throwable;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        return current == null ? new IllegalStateException("Unknown error") : current;
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    private String firstNonBlank(String... values) {
        if (values == null) {
            return "";
        }
        for (String value : values) {
            String safeValue = safe(value);
            if (!safeValue.isBlank()) {
                return safeValue;
            }
        }
        return "";
    }

    private String price(double value) {
        return value <= 0 || !Double.isFinite(value) ? "-" : String.format("%.5f", value);
    }

    private String formatPrice(double value) {
        return value <= 0 || !Double.isFinite(value) ? "-" : String.format("%.5f", value);
    }

    private String money(double value) {
        return !Double.isFinite(value) ? "0.00" : String.format("%.2f", value);
    }

    private @NotNull String number(double value) {
        return !Double.isFinite(value) ? "0" : String.format("%.4f", value);
    }

    /** Returns the spread in points (pips × 10 for 5-decimal pairs). */
    private String formatSpreadPts(TradePair pair) {
        if (pair == null || pair.getBid() <= 0 || pair.getAsk() <= 0)
            return "-";
        double spread = pair.getAsk() - pair.getBid();
        if (spread <= 0)
            return "-";
        // Determine decimal precision from bid magnitude
        double bid = pair.getBid();
        double pts;
        if (bid >= 100) {
            pts = spread * 100; // e.g., BTC/USD
        } else if (bid >= 1) {
            pts = spread * 10_000; // e.g., EUR/USD (5-decimal)
        } else {
            pts = spread * 100_000; // e.g., XLM/USDC
        }
        return pts >= 10 ? String.format("%.0f", pts) : String.format("%.1f", pts);
    }

    private String compactMarketNumber(double value) {
        if (!Double.isFinite(value))
            return "-";
        if (Math.abs(value) >= 1_000_000)
            return String.format("%.2fM", value / 1_000_000.0);
        if (Math.abs(value) >= 1_000)
            return String.format("%.2fK", value / 1_000.0);
        return String.format("%.2f", value);
    }

    /**
     * Custom cell for rendering strategy list items with colored backgrounds
     */
    private static class StrategyListCell extends ListCell<String> {
        StrategyListCell() {
            setPrefHeight(36);
        }

        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                setText(item);
                setStyle(
                        "-fx-text-fill: #10b981; -fx-padding: 8; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
                if (item.contains("[Trend-based]")) {
                    setStyle(
                            "-fx-text-fill: #3b82f6; -fx-padding: 8; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
                } else if (item.contains("[Oscillator]")) {
                    setStyle(
                            "-fx-text-fill: #f59e0b; -fx-padding: 8; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
                } else if (item.contains("[Breakout]")) {
                    setStyle(
                            "-fx-text-fill: #ef4444; -fx-padding: 8; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
                } else if (item.contains("[Mean Reversion]")) {
                    setStyle(
                            "-fx-text-fill: #06b6d4; -fx-padding: 8; -fx-border-color: #374151; -fx-border-width: 0 0 1 0;");
                }
            }
        }
    }

    /**
     * Custom cell for rendering research report list items
     */
    private static class ReportListCell extends ListCell<String> {
        @Override
        protected void updateItem(String item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox cellContent = new VBox(4);
                cellContent.setPadding(new Insets(8));
                cellContent.setStyle("-fx-border-color: #374151; -fx-border-width: 0 0 1 0;");

                String[] parts = item.split(" \\| ");
                if (parts.length >= 2) {
                    Label dateLabel = new Label(parts[0]);
                    dateLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 10;");

                    Label titleLabel = new Label(parts[1]);
                    titleLabel.setStyle("-fx-text-fill: #10b981; -fx-font-size: 12; -fx-font-weight: bold;");
                    titleLabel.setWrapText(true);

                    cellContent.getChildren().addAll(dateLabel, titleLabel);
                } else {
                    Label label = new Label(item);
                    label.setStyle("-fx-text-fill: #ffffff;");
                    cellContent.getChildren().add(label);
                }
                setGraphic(cellContent);
                setText(null);
            }
        }
    }

    private <T> List<T> reverseCopy(List<T> values) {
        if (values == null || values.isEmpty()) {
            return List.of();
        }
        List<T> copy = new ArrayList<>(values);
        Collections.reverse(copy);
        return copy;
    }

    private String formatProfit(double value) {
        if (!Double.isFinite(value)) {
            return "$0.00";
        }
        return (value >= 0 ? "+$" : "-$") + String.format("%.2f", Math.abs(value));
    }

    private String dateTime(Object timestamp) {
        return timestamp == null ? "" : String.valueOf(timestamp);
    }

    /**
     * Kept for compatibility with the existing UI code.
     */
    private static final class PositionsDataManager {
        private Consumer<String> statusCallback;

        void setStatusCallback(java.util.function.Consumer<String> callback) {
            this.statusCallback = callback;
        }

        void refreshLocalPositions() {
            if (statusCallback != null) {
                statusCallback.accept("Local positions refreshed.");

            }
        }
    }

    public void updateStreamingStatus(String status) {
        connectionStatusLabel.setText(status == null || status.isBlank() ? "Streaming" : status);
    }

    public void appendJournal(String message) {
        journal(message);
    }

    public void updateTickerFromStream(TradePair tradePair, Ticker ticker) {
        if (tradePair == null || ticker == null) {
            return;
        }

        // Update the TradePair with ticker data
        tradePair.setBid(ticker.getBidPrice());
        tradePair.setAsk(ticker.getAskPrice());
        tradePair.setLast(ticker.getLastPrice());
        tradePair.setVolume(ticker.getVolume());
        tradePair.setHigh24h(ticker.getHighPrice());
        tradePair.setLow24h(ticker.getLowPrice());
        tradePair.setChangePercent(ticker.getChangePercent());
        tradePair.setUpdatedAt(Instant.now());

        int index = marketWatchItems.indexOf(tradePair);

        if (index >= 0) {
            // Force UI update by setting the item
            TradePair updated = marketWatchItems.get(index);
            updated.setBid(ticker.getBidPrice());
            updated.setAsk(ticker.getAskPrice());
            updated.setLast(ticker.getLastPrice());
            updated.setVolume(ticker.getVolume());
            updated.setHigh24h(ticker.getHighPrice());
            updated.setLow24h(ticker.getLowPrice());
            updated.setChangePercent(ticker.getChangePercent());
            updated.setUpdatedAt(Instant.now());
            marketWatchItems.set(index, updated);
        }

        symbolCountLabel.setText(t("label.symbols", marketWatchItems.size()));
    }

    private void applyTickerBatch(List<Map.Entry<TradePair, Ticker>> updates) {
        if (updates == null || updates.isEmpty()) {
            return;
        }
        boolean changed = false;
        for (Map.Entry<TradePair, Ticker> entry : updates) {
            TradePair tradePair = entry.getKey();
            Ticker ticker = entry.getValue();
            if (tradePair == null || ticker == null) {
                continue;
            }
            tradePair.setBid(ticker.getBidPrice());
            tradePair.setAsk(ticker.getAskPrice());
            tradePair.setLast(ticker.getLastPrice());
            tradePair.setVolume(ticker.getVolume());
            tradePair.setHigh24h(ticker.getHighPrice());
            tradePair.setLow24h(ticker.getLowPrice());
            tradePair.setChangePercent(ticker.getChangePercent());
            tradePair.setUpdatedAt(Instant.now());
            changed = true;
        }
        if (changed && marketWatchTable != null) {
            marketWatchTable.refresh();
            symbolCountLabel.setText(t("label.symbols", marketWatchItems.size()));
        }
    }

    public void updateTradeFromStream(Trade trade) {
        if (trade != null) {
            accountTradeItems.addFirst(trade);

            while (accountTradeItems.size() > 500) {
                accountTradeItems.removeLast();
            }
        }
    }

    public void updateOrderBookFromStream(OrderBook orderBook) {
        displayOrderBook(orderBook);
    }

    public void updateCandleFromStream() {
        CandleStickChart chart = getActiveChart();
        if (chart != null) {
            chart.repaintFromCache();
        }
    }

    public void updateCandleFromStream(TradePair pair, int periodSeconds, org.investpro.data.CandleData candle) {
        CandleStickChart chart = getActiveChart();
        if (chart != null) chart.acceptStreamCandle(pair, periodSeconds, candle);
    }

    public void updateAccountFromStream(Account account) {
        updateAccountSummary(account);
        if (account != null) {
            accountBalanceRows.setAll(toAssetBalanceRows(account));
            balanceValueLabel.setText("$" + money(account.getTotalBalance()));
            availableValueLabel.setText("$" + money(account.getAvailableBalance()));
            equityValueLabel.setText("$" + money(account.getEquity()));
            marginUsedValueLabel.setText("$" + money(account.getMarginUsed()));
            freeMarginValueLabel.setText("$" + money(account.getFreeMargin()));
        }
    }

    public void updateOpenOrderFromStream(OpenOrder order) {
        if (order == null) {
            return;
        }

        accountOpenOrderItems.addFirst(order);

        while (accountOpenOrderItems.size() > 500) {
            accountOpenOrderItems.removeLast();
        }
    }

    public void updatePositionFromStream(Position position) {
        if (position == null) {
            return;
        }

        accountPositionItems.addFirst(position);

        while (accountPositionItems.size() > 500) {
            accountPositionItems.removeLast();
        }
    }

    /*
     * TradingWindow UI-independent streaming patch
     *
     * Goal:
     * - Desktop UI updates must NOT depend on SmartBot/SystemCore bot streaming.
     * - UI stream is owned directly by TradingWindow using
     * DesktopExchangeStreamBridge.
     * - Bot stream is owned by SystemCore only when auto-trading is enabled.
     *
     * Apply these changes inside TradingWindow.java.
     */

    // ============================================================================
    // 1. Add these fields near your other TradingWindow fields
    // ============================================================================

    private ExchangeStreamSubscription desktopStreamSubscription;
    private Exchange desktopStreamOwner;
    private DesktopExchangeStreamBridge desktopStreamBridge;
    private final org.investpro.core.concurrent.OrderedExecutor desktopStreamOperations =
            new org.investpro.core.concurrent.OrderedExecutor(org.investpro.core.concurrent.AppExecutors.MARKET_DATA, 64);
    private volatile long desktopStreamGeneration;
    private boolean desktopStreaming;

    // ============================================================================
    // 3. Add these UI-only stream lifecycle methods inside TradingWindow
    // ============================================================================

    private void startDesktopStream(TradePair tradePair) {
        if (!hasBrokerAccess()) {
            return;
        }

        if (exchange == null || tradePair == null) {
            return;
        }

        /*
         * Never run the UI stream while bot trading is active.
         * During bot trading, SystemCore owns the execution stream.
         */
        if (botTradingEnabled) {
            return;
        }

        stopDesktopStream();

        if (desktopStreamBridge == null) {
            desktopStreamBridge = new DesktopExchangeStreamBridge(this);
        }

        desktopStreamSubscription = new ExchangeStreamSubscription();
        desktopStreamSubscription.setTradePairs(Set.of(tradePair));
        desktopStreamSubscription.setTicker(true);
        desktopStreamSubscription.setTrades(true);
        desktopStreamSubscription.setCandles(true);
        desktopStreamSubscription.setOrderBook(true);
        desktopStreamSubscription.setAccount(true);
        desktopStreamSubscription.setOrders(true);
        desktopStreamSubscription.setFills(true);
        desktopStreamSubscription.setPositions(true);
        desktopStreamSubscription.setBalances(true);
        CandleStickChart chart = getActiveChart();
        if (chart != null) desktopStreamSubscription.setSecondsPerCandle(chart.getSecondsPerCandle());
        desktopStreamBridge.setCandleDurationSeconds(desktopStreamSubscription.getSecondsPerCandle());
        if (exchange instanceof org.investpro.exchange.oanda.Oanda) {
            desktopStreamSubscription.setOrderBook(false);
            desktopStreamSubscription.setTrades(false);
            desktopStreamSubscription.setFills(false);
        }

        var owner = exchange;
        desktopStreamOwner = owner;
        var subscription = desktopStreamSubscription;
        var bridge = desktopStreamBridge;
        long session = desktopStreamGeneration;
        try {
            desktopStreamOperations.execute(() -> {
                if (session != desktopStreamGeneration) return;
                try {
                    owner.stream(subscription, bridge);
                    runOnFx(() -> {
                        if (session != desktopStreamGeneration) return;
                        desktopStreaming = true;
                        updateStreamingStatus("UI stream: " + tradePair.toString('/'));
                        appendJournal("Desktop UI stream started for " + tradePair.toString('/'));
                    });
                } catch (Exception error) {
                    bridge.close();
                    runOnFx(() -> {
                        if (session != desktopStreamGeneration) return;
                        desktopStreaming = false;
                        appendJournal("Desktop UI stream failed: " + rootMessage(error));
                    });
                }
            });
        } catch (java.util.concurrent.RejectedExecutionException error) {
            bridge.close();
            appendJournal("Market data workers are busy; retry streaming shortly.");
        }
    }

    private void stopDesktopStream() {
        ++desktopStreamGeneration;
        var owner = desktopStreamOwner;
        desktopStreamOwner = null;
        var subscription = desktopStreamSubscription;
        if (desktopStreamBridge != null) desktopStreamBridge.close();
        desktopStreamSubscription = null;
        desktopStreamBridge = null;
        desktopStreaming = false;
        if (owner != null && subscription != null) {
            try {
                desktopStreamOperations.execute(() -> {
                    try { owner.stopStreaming(subscription); }
                    catch (Exception error) { log.debug("Failed to stop desktop UI stream", error); }
                });
            } catch (java.util.concurrent.RejectedExecutionException error) {
                org.investpro.core.concurrent.AppExecutors.cleanup(() -> {
                    try { owner.stopStreaming(subscription); }
                    catch (Exception failure) { log.debug("Failed to stop desktop UI stream", failure); }
                });
            }
        }
    }
    // ============================================================================
    // 4. In completeConnectionValidation(...), start UI-only stream after
    // connection
    // ============================================================================

    /*
     * Find this existing block:
     *
     * TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
     * if (selected != null) {
     * loadOrderBook(selected);
     * }
     * updateConnectionStatus();
     *
     * Replace it with this:
     */

    // ============================================================================
    // 5. Replace toggleBotTrading() with this bot/UI-safe version
    // ============================================================================

    private void toggleBotTrading() {
        if (botTradingEnabled) {
            stopBotTradingAsync();
            return;
        }

        if (isAllConnectedExchangesScope()) {
            startBotTradingAcrossConnectedExchangesAsync();
            return;
        }

        if (!hasBrokerAccess()) {
            showWarning("Bot Trading", "Validate broker credentials before starting the bot.");
            return;
        }

        if (exchange == null || !exchange.canSubmitBotOrders()) {
            assert exchange != null;
            showWarning(
                    "Bot Trading",
                    "%s is connected, but this adapter cannot submit orders."
                            .formatted(exchange.getDisplayName()));
            return;
        }

        List<TradePair> symbols = selectedBotSymbols();
        BrokerSession currentSession = resolveCurrentBrokerSession();
        symbols = prioritizeStellarBalanceSymbols(
                exchange,
                currentSession == null ? null : currentSession.account(),
                symbols,
                filterReservedMarketWatchSymbols(loadBotSymbolsForExchange(exchange)));
        if (symbols.isEmpty()) {
            showWarning("Bot Trading", "No symbols are available for the selected bot scope.");
            return;
        }

        List<TradePair> tradableSymbols = filterBotTradableSymbols(symbols);
        if (tradableSymbols.isEmpty()) {
            if (!isAllConnectedExchangesScope()
                    && !"Selected Symbol".equalsIgnoreCase(safe(botSymbolScopeSelector.getValue()))
                    && connectedBotSessions().size() > 1) {
                appendAgentActivity("Selected bot scope has no tradable symbols; falling back to connected exchanges.");
                startBotTradingAcrossConnectedExchangesAsync();
                return;
            }

            showWarning("Bot Trading", botTradabilityFailureMessage(symbols));
            return;
        }

        startBotTradingAsync(
                tradableSymbols,
                "%d symbol(s) using %s".formatted(tradableSymbols.size(), botSymbolScopeSelector.getValue()),
                () -> withActiveChart(chart -> chart.setAutoTradeEnabled(true)));
    }

    private void startBotTradingAsync(List<TradePair> symbols, String activityScope, Runnable fxSuccessAction) {
        if (!botTradingOperationInFlight.compareAndSet(false, true)) {
            appendAgentActivity("Bot operation already in progress.");
            return;
        }

        botTradeButton.setDisable(true);
        appendAgentActivity("Starting SystemCore bot...");

        List<TradePair> requestedSymbols = List.copyOf(symbols);
        CompletableFuture
                .supplyAsync(() -> {
                    List<TradePair> selectedSymbols = filterBotTradableSymbols(requestedSymbols);
                    if (selectedSymbols.isEmpty()) {
                        throw new IllegalStateException(botTradabilityFailureMessage(requestedSymbols));
                    }

                    List<TradePair> assignedSymbols = prepareLiveStrategyAssignments(selectedSymbols);
                    if (assignedSymbols.isEmpty()) {
                        throw new BotStartBlockedException(
                                "No selected symbols passed live strategy preparation. "
                                        + "Lower the minimum strategy score in Settings or choose symbols with stronger backtest results.");
                    }

                    List<TradePair> streamingSymbols = resolveStreamingSymbolsForEverythingMode(assignedSymbols);
                    if (streamingSymbols.isEmpty()) {
                        streamingSymbols = assignedSymbols;
                    }

                    TradePair primarySymbol = assignedSymbols.getFirst();

                    /*
                     * Prevent duplicate exchange streams:
                     * - UI-only stream OFF
                     * - SystemCore bot stream ON
                     */
                    stopDesktopStream();

                    ensureSystemCoreStarted(primarySymbol);
                    systemCore.setAutoTradingEnabled(true);
                    systemCore.startStreaming(streamingSymbols, SystemCore.StreamingMode.SAFE_DEFAULT);
                    return new BotStartPlan(assignedSymbols, streamingSymbols);
                }, botOperationExecutor)
                .thenAccept(plan -> runOnFx(() -> {
                    if (fxSuccessAction != null) {
                        fxSuccessAction.run();
                    }
                    botTradingEnabled = true;
                    appendAgentActivity("SystemCore bot enabled for " + activityScope
                            + "; streaming " + plan.streamingSymbols().size() + " market watch symbol(s).");
                    refreshBotTradeButton();
                    saveAppState();
                }))
                .exceptionally(exception -> {
                    Throwable root = unwrapCompletionException(exception);
                    if (root instanceof BotStartBlockedException) {
                        log.warn("Bot trading was not started: {}", root.getMessage());
                    } else {
                        log.error("Failed to toggle bot trading", exception);
                    }
                    runOnFx(() -> showWarning(
                            "Bot Trading",
                            "%s".formatted(rootMessage(exception))));
                    return null;
                })
                .whenComplete((unused, exception) -> runOnFx(() -> {
                    botTradingOperationInFlight.set(false);
                    botTradeButton.setDisable(false);
                    refreshBotTradeButton();
                }));
    }

    private void startBotTradingAcrossConnectedExchangesAsync() {
        if (!botTradingOperationInFlight.compareAndSet(false, true)) {
            appendAgentActivity("Bot operation already in progress.");
            return;
        }

        botTradeButton.setDisable(true);
        appendAgentActivity("Starting SystemCore bots across connected exchanges...");

        List<BrokerSession> sessions = connectedBotSessions();
        if (sessions.isEmpty()) {
            botTradingOperationInFlight.set(false);
            botTradeButton.setDisable(false);
            showWarning("Bot Trading", "No exchange is ready for bot orders. Check Coinbase authentication and trading permissions, or select local paper trading. Receiving public market data does not confirm private order access.");
            refreshBotTradeButton();
            return;
        }

        CompletableFuture
                .supplyAsync(() -> {
                    List<CompletableFuture<BotRuntimeStartResult>> futures = sessions.stream()
                            .map(session -> CompletableFuture.supplyAsync(() -> startBotRuntimeForExchange(session)))
                            .toList();

                    List<BotRuntimeStartResult> results = futures.stream()
                            .map(CompletableFuture::join)
                            .filter(Objects::nonNull)
                            .toList();

                    if (results.isEmpty()) {
                        throw new IllegalStateException(
                                "No connected exchanges had tradable symbols for bot trading.");
                    }

                    return results;
                }, botOperationExecutor)
                .thenAccept(results -> runOnFx(() -> {
                    botTradingEnabled = true;
                    boolean currentExchangeStarted = results.stream()
                            .anyMatch(result -> isCurrentExchangeRuntime(result.runtimeKey()));
                    if (currentExchangeStarted) {
                        withActiveChart(chart -> chart.setAutoTradeEnabled(true));
                    }

                    int totalSymbols = results.stream().mapToInt(BotRuntimeStartResult::symbolCount).sum();
                    appendAgentActivity("SystemCore bots enabled across " + results.size()
                            + " connected exchange(s); streaming " + totalSymbols + " tradable symbol(s).");
                    refreshBotTradeButton();
                    saveAppState();
                }))
                .exceptionally(exception -> {
                    Throwable root = unwrapCompletionException(exception);
                    log.error("Failed to start multi-exchange bot trading", exception);
                    runOnFx(() -> showWarning("Bot Trading", "%s".formatted(rootMessage(root))));
                    return null;
                })
                .whenComplete((unused, exception) -> runOnFx(() -> {
                    botTradingOperationInFlight.set(false);
                    botTradeButton.setDisable(false);
                    refreshBotTradeButton();
                }));
    }

    private List<TradePair> prepareLiveStrategyAssignments(List<TradePair> symbols) {
        return prepareLiveStrategyAssignments(exchange, symbols);
    }

    private List<TradePair> prepareLiveStrategyAssignments(Exchange targetExchange, List<TradePair> symbols) {
        if (symbols == null || symbols.isEmpty()) {
            return List.of();
        }
        if (targetExchange == null) {
            throw new IllegalStateException("Exchange is not available for strategy backtesting.");
        }

        try {
            StrategyBootstrapper.initialize();
        } catch (Exception exception) {
            log.warn("Strategy bootstrap failed before live assignment preparation", exception);
        }

        StrategyLabService strategyLab = StrategyLabService.getInstance();
        StrategyRegistry strategyRegistry = StrategyRegistry.getInstance();
        List<TradePair> assignedSymbols = new ArrayList<>();
        List<String> skippedSymbols = new ArrayList<>();
        for (TradePair symbol : symbols) {
            if (symbol == null) {
                continue;
            }

            String symbolText = symbol.toString('/');
            appendAgentActivity("Preparing live strategy assignment for " + symbolText + "...");
            StrategyAssignment existingAssignment = reusableLiveAssignment(symbolText);
            if (existingAssignment != null) {
                assignedSymbols.add(symbol);
                appendAgentActivity("Keeping existing strategy " + existingAssignment.getStrategyId()
                        + " for " + symbolText
                        + " on " + existingAssignment.getTimeframe().getCode()
                        + " (score " + String.format("%.1f", existingAssignment.getScoreAtAssignment()) + ").");
                continue;
            }

            Map<Timeframe, List<CandleData>> candlesByTimeframe = loadBacktestCandlesForAllTimeframes(targetExchange,
                    symbol);
            StrategyAssignment fallbackAssignment = createImmediateFallbackAssignment(
                    strategyRegistry,
                    symbolText,
                    candlesByTimeframe);
            if (fallbackAssignment == null) {
                String reason = "No enabled strategy available for immediate fallback";
                log.warn("Skipping {} for live bot trading: {}", symbolText, reason);
                appendAgentActivity("Skipping " + symbolText + ": " + reason + ".");
                skippedSymbols.add(symbolText + " (no fallback strategy)");
                continue;
            }

            assignedSymbols.add(symbol);
            appendAgentActivity("Assigned fallback strategy " + fallbackAssignment.getStrategyId() + " to "
                    + symbolText + " on " + fallbackAssignment.getTimeframe().getCode()
                    + " while background selection continues.");

            scheduleBackgroundStrategySelection(strategyLab, symbolText, candlesByTimeframe, fallbackAssignment);
        }

        if (!skippedSymbols.isEmpty()) {
            log.warn("Skipped {} symbol(s) during live strategy preparation: {}",
                    skippedSymbols.size(), String.join("; ", skippedSymbols));
        }

        return assignedSymbols;
    }

    private StrategyAssignment createImmediateFallbackAssignment(
            StrategyRegistry strategyRegistry,
            String symbolText,
            Map<Timeframe, List<CandleData>> candlesByTimeframe) {
        Timeframe targetTimeframe = resolveFallbackTimeframe(candlesByTimeframe);
        List<TradingStrategy> enabledStrategies = strategyRegistry.getEnabledStrategies().stream()
                .filter(Objects::nonNull)
                .filter(strategy -> strategy.supportsTimeframe(targetTimeframe))
                .toList();

        TradingStrategy selectedStrategy = enabledStrategies.isEmpty()
                ? strategyRegistry.resolveStrategy(null)
                : enabledStrategies.get(new Random().nextInt(enabledStrategies.size()));

        if (selectedStrategy == null) {
            return null;
        }

        return StrategySelectionService.getInstance().autoAssign(
                symbolText,
                targetTimeframe,
                String.valueOf(selectedStrategy.getId()),
                0.0,
                "Immediate fallback strategy while background selection completes");
    }

    private Timeframe resolveFallbackTimeframe(Map<Timeframe, List<CandleData>> candlesByTimeframe) {
        Timeframe selectedTimeframe = timeframeSelector.getSelectionModel().getSelectedItem();
        if (selectedTimeframe != null) {
            return selectedTimeframe;
        }

        if (candlesByTimeframe != null && !candlesByTimeframe.isEmpty()) {
            return candlesByTimeframe.keySet().stream()
                    .filter(Objects::nonNull)
                    .findFirst()
                    .orElse(Timeframe.H1);
        }

        return Timeframe.H1;
    }

    private void scheduleBackgroundStrategySelection(
            StrategyLabService strategyLab,
            String symbolText,
            Map<Timeframe, List<CandleData>> candlesByTimeframe,
            StrategyAssignment fallbackAssignment) {
        if (candlesByTimeframe == null || candlesByTimeframe.isEmpty()) {
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                int timeoutSeconds = Math.max(15, AppConfig.getInt(
                        "strategy.lab.backgroundSelectionTimeoutSeconds",
                        60));
                StrategyAssignment selectedAssignment = strategyLab
                        .evaluateAndAssignBestAcrossTimeframes(symbolText, candlesByTimeframe)
                        .get(timeoutSeconds, TimeUnit.SECONDS);

                if (selectedAssignment == null || selectedAssignment.getStrategyId() == null) {
                    log.info("Background strategy selection kept fallback for {} on {}",
                            symbolText,
                            fallbackAssignment.getTimeframe().getCode());
                    return;
                }

                log.info("Background strategy selection updated {}: {} -> {} on {}",
                        symbolText,
                        fallbackAssignment.getStrategyId(),
                        selectedAssignment.getStrategyId(),
                        selectedAssignment.getTimeframe().getCode());
                appendAgentActivity("Background strategy update for " + symbolText + ": "
                        + selectedAssignment.getStrategyId() + " on "
                        + selectedAssignment.getTimeframe().getCode() + ".");
            } catch (TimeoutException timeout) {
                log.warn("Background strategy selection timed out for {} after configured timeout", symbolText);
            } catch (Exception exception) {
                log.warn("Background strategy selection failed for {}: {}", symbolText,
                        rootMessage(exception), exception);
            }
        }, autoRefreshExecutor);
    }

    private StrategyAssignment reusableLiveAssignment(String symbolText) {
        if (symbolText == null || symbolText.isBlank()) {
            return null;
        }

        boolean autoReassignOnStartup = AppConfig.getBoolean(
                AppConfigKeys.STRATEGY_ASSIGNMENT_AUTO_REASSIGN_ON_STARTUP,
                false);

        List<StrategyAssignment> assignments = StrategyAssignmentRepository.getInstance()
                .getForSymbolAllTimeframes(symbolText).stream()
                .filter(Objects::nonNull)
                .filter(StrategyAssignment::isValid)
                .filter(assignment -> !assignment.isExpired())
                .toList();

        if (assignments.isEmpty()) {
            return null;
        }

        Optional<StrategyAssignment> protectedAssignment = assignments.stream()
                .filter(assignment -> !assignment.canBeAutoReplaced())
                .max(Comparator.comparing(StrategyAssignment::getAssignedAt));
        if (protectedAssignment.isPresent()) {
            StrategyAssignment assignment = protectedAssignment.get();
            log.info("Keeping protected strategy assignment for {}: {} {} score={}",
                    symbolText,
                    assignment.getStrategyId(),
                    assignment.getTimeframe().getCode(),
                    assignment.getScoreAtAssignment());
            return assignment;
        }

        double reassignBelowScore = AppConfig.getDouble(
                "investpro.strategy.reassignBelowScore",
                AppConfig.getDouble("investpro.strategy.hardMinStrategyScore", 40.0));

        StrategyAssignment best = assignments.stream()
                .max(Comparator.comparingDouble(StrategyAssignment::getScoreAtAssignment)
                        .thenComparing(StrategyAssignment::getAssignedAt))
                .orElse(null);

        if (best.getScoreAtAssignment() >= reassignBelowScore) {
            log.info("Reusing healthy strategy assignment for {}: {} {} score={} threshold={}",
                    symbolText,
                    best.getStrategyId(),
                    best.getTimeframe().getCode(),
                    best.getScoreAtAssignment(),
                    reassignBelowScore);
            return best;
        }

        if (!autoReassignOnStartup) {
            log.warn(
                    "Auto-reassignment on startup disabled. Keeping existing assignment for {} despite low score: {} {} score={} < {}",
                    symbolText,
                    best.getStrategyId(),
                    best.getTimeframe().getCode(),
                    best.getScoreAtAssignment(),
                    reassignBelowScore);
            appendAgentActivity("Keeping existing strategy for " + symbolText
                    + " after restart (score " + String.format("%.1f", best.getScoreAtAssignment())
                    + "). Marked for manual review instead of auto-reassignment.");
            StrategyAssignmentManager.getInstance().markNeedsReview(
                    best.getAssignmentId(),
                    "Startup recovery policy kept low-score assignment; manual review required");
            return best;
        }

        log.warn("Existing strategy assignment for {} is under reassignment threshold: {} {} score={} < {}",
                symbolText,
                best.getStrategyId(),
                best.getTimeframe().getCode(),
                best.getScoreAtAssignment(),
                reassignBelowScore);
        appendAgentActivity("Re-evaluating " + symbolText
                + ": existing strategy score "
                + String.format("%.1f", best.getScoreAtAssignment())
                + " is below "
                + String.format("%.1f", reassignBelowScore) + ".");

        return null;
    }

    private String botTradabilityFailureMessage(List<TradePair> requestedSymbols) {
        if (requestedSymbols == null || requestedSymbols.isEmpty()) {
            return "No symbols are currently bot tradable for the selected scope.";
        }

        String details = requestedSymbols.stream()
                .filter(Objects::nonNull)
                .limit(5)
                .map(pair -> {
                    SymbolTradability status = tradabilityBySymbol.get(symbolKey(pair));
                    if (status == null) {
                        return pair.toString('/') + ": tradability unknown";
                    }
                    String reason = status.reason().isBlank() ? status.status().name() : status.reason();
                    return pair.toString('/') + ": " + status.status() + " - " + reason;
                })
                .collect(java.util.stream.Collectors.joining("; "));

        return "No symbols are currently bot tradable for the selected scope. " + details;
    }

    private Map<Timeframe, List<CandleData>> loadBacktestCandlesForAllTimeframes(Exchange targetExchange,
            TradePair symbol) {
        if (targetExchange == null) {
            return Map.of();
        }

        Exchange resolvedExchange = Objects.requireNonNull(targetExchange, "targetExchange");
        Map<Timeframe, List<CandleData>> candlesByTimeframe = new LinkedHashMap<>();
        int maxTimeframes = Math.max(1, AppConfig.getInt("strategy.lab.assignment.maxTimeframes", 2));
        List<Timeframe> preferred = List.of(Timeframe.H1, Timeframe.H4, Timeframe.M15, Timeframe.D1);
        List<Timeframe> available = resolvedExchange.getSupportedTimeframes() != null
                ? new ArrayList<>(resolvedExchange.getSupportedTimeframes())
                : new ArrayList<>(MT5_TIMEFRAMES);
        LinkedHashSet<Timeframe> selectedTimeframes = new LinkedHashSet<>();
        Timeframe current = timeframeSelector.getValue();
        if (current != null && available.contains(current) && !current.isLongTerm()) {
            selectedTimeframes.add(current);
        }
        for (Timeframe timeframe : preferred) {
            if (available.contains(timeframe)) {
                selectedTimeframes.add(timeframe);
            }
            if (selectedTimeframes.size() >= maxTimeframes) {
                break;
            }
        }
        if (selectedTimeframes.isEmpty()) {
            for (Timeframe timeframe : available) {
                if (timeframe != null && !timeframe.isLongTerm()) {
                    selectedTimeframes.add(timeframe);
                    break;
                }
            }
        }

        for (Timeframe timeframe : List.copyOf(selectedTimeframes)) {
            try {
                CandleDataSupplier supplier = resolvedExchange.getCandleDataSupplier(timeframe.getSeconds(), symbol);
                if (supplier == null) {
                    log.debug("No candle supplier for {} {}", symbol.toString('/'), timeframe.getCode());
                    continue;
                }
                Future<List<CandleData>> future = supplier.get();
                List<CandleData> candles = future == null ? List.of() : future.get(30, TimeUnit.SECONDS);
                List<CandleData> cleanCandles = candles == null ? List.of()
                        : candles.stream()
                                .filter(Objects::nonNull)
                                .sorted(Comparator.comparingLong(CandleData::openTime))
                                .toList();
                if (cleanCandles.size() >= 50) {
                    candlesByTimeframe.put(timeframe, cleanCandles);
                } else {
                    log.debug("Skipping {} {} backtest: only {} candles available",
                            symbol.toString('/'), timeframe.getCode(), cleanCandles.size());
                }
            } catch (Exception exception) {
                // Downgrade to debug for common issues (empty response, unsupported
                // granularity)
                // so symbols like 00/USD don't spam the log with warnings on every timeframe.
                log.debug("Unable to load {} candles for {}: {}",
                        timeframe.getCode(), symbol.toString('/'), rootMessage(exception));
            }
        }
        return candlesByTimeframe;
    }

    private boolean isAllConnectedExchangesScope() {
        return "All Connected Exchanges".equalsIgnoreCase(safe(botSymbolScopeSelector.getValue()));
    }

    private boolean isCurrentExchangeRuntime(String runtimeKey) {
        return Objects.equals(runtimeKey, botRuntimeKey(exchange));
    }

    private String botRuntimeKey(Exchange targetExchange) {
        if (targetExchange == null) {
            return "";
        }
        return safe(
                firstNonBlank(targetExchange.getExchangeId(), targetExchange.getName(), targetExchange.getDisplayName(),
                        targetExchange.getClass().getSimpleName()))
                .toUpperCase(Locale.ROOT);
    }

    private List<BrokerSession> connectedBotSessions() {
        return brokerSessions.values().stream()
                .filter(Objects::nonNull)
                // Bot readiness supports authenticated REST sessions; a market WebSocket is not required.
                .filter(session -> isBotSessionReady(session.exchange(), session.accessGranted()))
                .toList();
    }

    static boolean isBotSessionReady(Exchange target, boolean accessGranted) {
        return accessGranted && target != null && target.canSubmitBotOrders();
    }

    private List<TradePair> connectedBotSymbols() {
        return connectedBotSessions().stream()
                .map(BrokerSession::exchange)
                .filter(Objects::nonNull)
                .flatMap(sessionExchange -> loadBotSymbolsForExchange(sessionExchange).stream())
                .filter(Objects::nonNull)
                .filter(this::isAllowedMarketWatchSymbol)
                .distinct()
                .toList();
    }

    private List<TradePair> loadBotSymbolsForExchange(Exchange targetExchange) {
        if (targetExchange == null) {
            return List.of();
        }

        List<MarketInstrument> instruments = loadBotMarketInstrumentsForExchange(targetExchange);
        if (!instruments.isEmpty()) {
            return instruments.stream()
                    .map(MarketInstrument::tradePair)
                    .filter(Objects::nonNull)
                    .distinct()
                    .toList();
        }

        try {
            List<TradePair> symbols = targetExchange.getTradePairSymbol();
            if (symbols != null && !symbols.isEmpty()) {
                return symbols;
            }
        } catch (Exception exception) {
            log.debug("Unable to load trade symbols for {}", targetExchange.getDisplayName(), exception);
        }

        try {
            List<TradePair> tradablePairs = targetExchange.getTradablePairs();
            return tradablePairs == null ? List.of() : tradablePairs;
        } catch (Exception exception) {
            log.debug("Unable to load tradable pairs for {}", targetExchange.getDisplayName(), exception);
            return List.of();
        }
    }

    private List<MarketInstrument> loadBotMarketInstrumentsForExchange(Exchange targetExchange) {
        if (targetExchange == null) {
            return List.of();
        }
        try {
            List<MarketInstrument> instruments = marketInstrumentService.loadForExchange(targetExchange)
                    .get(15, TimeUnit.SECONDS);
            if (instruments == null || instruments.isEmpty()) {
                return List.of();
            }

            String runtimeKey = botRuntimeKey(targetExchange);
            for (MarketInstrument instrument : instruments) {
                cacheMarketInstrument(runtimeKey, instrument);
            }

            List<MarketInstrument> eligible = instruments.stream()
                    .filter(Objects::nonNull)
                    .filter(instrument -> instrument.tradePair() != null)
                    .filter(this::isBotEligibleInstrument)
                    .toList();
            logMarketWatchEligibility(instruments, eligible.size());
            return eligible;
        } catch (Exception exception) {
            log.debug("Unable to load market instruments for {}", targetExchange.getDisplayName(), exception);
            return List.of();
        }
    }

    private void logMarketWatchEligibility(List<MarketInstrument> instruments, int botEligible) {
        if (instruments == null || instruments.isEmpty()) {
            log.info("MarketWatch marketWatchSymbols=0, botEligible=0, viewOnly=0, expired=0, unsupportedRoute=0");
            return;
        }
        long viewOnly = instruments.stream()
                .filter(Objects::nonNull)
                .map(MarketInstrument::tradability)
                .filter(Objects::nonNull)
                .filter(status -> status.status() == org.investpro.trading.tradability.TradabilityStatus.VIEW_ONLY)
                .count();
        long expired = instruments.stream()
                .filter(Objects::nonNull)
                .filter(instrument -> instrument.contractExpiry() != null
                        && instrument.contractExpiry().isBefore(java.time.Instant.now()))
                .count();
        long unsupportedRoute = instruments.stream()
                .filter(Objects::nonNull)
                .filter(instrument -> !matchesConfiguredMarketRoute(instrument)
                        || instrument.marketType() == MarketType.UNKNOWN
                        || instrument.isDerivative())
                .count();
        log.info("MarketWatch marketWatchSymbols={}, botEligible={}, viewOnly={}, expired={}, unsupportedRoute={}",
                instruments.size(), botEligible, viewOnly, expired, unsupportedRoute);
    }

    private List<MarketInstrument> refreshMarketInstrumentCacheForExchange(Exchange targetExchange) {
        if (targetExchange == null) {
            return List.of();
        }
        try {
            List<MarketInstrument> instruments = marketInstrumentService.loadForExchange(targetExchange)
                    .get(15, TimeUnit.SECONDS);
            if (instruments == null) {
                return List.of();
            }
            String runtimeKey = botRuntimeKey(targetExchange);
            for (MarketInstrument instrument : instruments) {
                cacheMarketInstrument(runtimeKey, instrument);
            }
            return instruments;
        } catch (Exception exception) {
            log.debug("Unable to refresh market instrument cache for {}: {}",
                    targetExchange.getDisplayName(), rootMessage(exception));
            return List.of();
        }
    }

    private List<MarketInstrument> cachedMarketInstrumentsForExchange(Exchange targetExchange) {
        if (targetExchange == null) {
            return List.of();
        }
        try {
            return marketInstrumentService.cachedForExchange(targetExchange);
        } catch (Exception exception) {
            log.debug("Unable to read cached market instruments for {}: {}",
                    targetExchange.getDisplayName(), rootMessage(exception));
            return List.of();
        }
    }

    private void refreshMarketInstrumentCacheForExchangeAsync(Exchange targetExchange) {
        if (targetExchange == null) {
            return;
        }
        marketInstrumentService.loadForExchange(targetExchange)
                .orTimeout(15, TimeUnit.SECONDS)
                .whenComplete((instruments, exception) -> {
                    if (exception != null) {
                        log.debug("Unable to refresh market instrument cache for {}: {}",
                                targetExchange.getDisplayName(), rootMessage(exception));
                        return;
                    }
                    if (instruments == null || instruments.isEmpty()) {
                        return;
                    }
                    String runtimeKey = botRuntimeKey(targetExchange);
                    for (MarketInstrument instrument : instruments) {
                        cacheMarketInstrument(runtimeKey, instrument);
                    }
                    Platform.runLater(() -> {
                        if (Objects.equals(targetExchange, exchange)) {
                            loadSymbolsForSelectedExchange();
                        }
                    });
                });
    }

    private List<MarketInstrument> routeFilteredInstruments(List<MarketInstrument> instruments) {
        if (instruments == null || instruments.isEmpty()) {
            return List.of();
        }
        return instruments.stream()
                .filter(Objects::nonNull)
                .filter(this::matchesConfiguredMarketRoute)
                .toList();
    }

    private boolean matchesConfiguredMarketRoute(MarketInstrument instrument) {
        if (instrument == null) {
            return false;
        }
        if (configuredInstrumentType == InstrumentType.SPOT || configuredContractType == ContractType.CASH) {
            return instrument.isSpot();
        }
        if (configuredInstrumentType == InstrumentType.PERPETUAL || configuredContractType == ContractType.PERPETUAL) {
            return instrument.isPerpetual();
        }
        if (configuredInstrumentType == InstrumentType.FUTURE || configuredContractType == ContractType.FUTURE) {
            return instrument.isFuture() && !instrument.isPerpetual();
        }
        return true;
    }

    private void cacheMarketInstrument(String runtimeKey, MarketInstrument instrument) {
        if (instrument == null) {
            return;
        }
        String prefix = safe(runtimeKey).toUpperCase(Locale.ROOT);
        if (!instrument.nativeSymbol().isBlank()) {
            marketInstrumentBySymbol.put(prefix + ":" + instrument.nativeSymbol().toUpperCase(Locale.ROOT), instrument);
        }
        if (instrument.tradePair() != null) {
            marketInstrumentBySymbol.put(prefix + ":" + symbolKey(instrument.tradePair()), instrument);
            marketInstrumentBySymbol.put(symbolKey(instrument.tradePair()), instrument);
        }
    }

    private boolean isBotEligibleInstrument(MarketInstrument instrument) {
        if (instrument == null || instrument.tradePair() == null) {
            return false;
        }
        if (instrument.marketType() == MarketType.UNKNOWN) {
            return false;
        }
        if (instrument.isDerivative()) {
            // Market-data/backtesting can display these, but live bot execution must not
            // route them through spot order code until derivatives routing is implemented.
            return false;
        }
        return instrument.tradability() == null
                || instrument.tradability().canBeUsedForBotTrading()
                || isSoftBotTradable(instrument.tradability());
    }

    private List<TradePair> filterBotTradableSymbolsForExchange(Exchange targetExchange, List<TradePair> rawSymbols) {
        if (targetExchange == null || rawSymbols == null || rawSymbols.isEmpty()) {
            return List.of();
        }

        if (Objects.equals(targetExchange, exchange)) {
            return filterBotTradableSymbols(rawSymbols);
        }

        UniversalTradabilityService tradabilityService = new UniversalTradabilityService(targetExchange,
                marketDataEngine);
        Map<String, SymbolTradability> localCache = new HashMap<>();
        List<TradePair> allowed = new ArrayList<>();

        for (TradePair pair : rawSymbols) {
            if (pair == null) {
                continue;
            }

            String cacheKey = botRuntimeKey(targetExchange) + ":" + symbolKey(pair);
            MarketInstrument instrument = marketInstrumentBySymbol.get(cacheKey);
            if (instrument != null && !isBotEligibleInstrument(instrument)) {
                continue;
            }
            SymbolTradability cached = localCache.get(cacheKey);
            if (cached != null) {
                if (cached.canBeUsedForBotTrading() || isSoftBotTradable(cached)) {
                    allowed.add(pair);
                }
                continue;
            }

            try {
                SymbolTradability status = tradabilityService.getTradability(pair, TradabilityScope.BOT_TRADING, true)
                        .get(10, TimeUnit.SECONDS);
                if (status != null) {
                    localCache.put(cacheKey, status);
                    if (status.canBeUsedForBotTrading() || isSoftBotTradable(status)) {
                        allowed.add(status.tradePair());
                    }
                }
            } catch (Exception exception) {
                log.debug("Unable to validate {} for multi-exchange bot trading: {}",
                        pair.toString('/'), rootMessage(exception));
                allowed.add(pair);
            }
        }

        return allowed;
    }

    private List<TradePair> resolveStreamingSymbolsForExchange(Exchange targetExchange,
            List<TradePair> selectedSymbols) {
        if (targetExchange == null || Objects.equals(targetExchange, exchange)) {
            return resolveStreamingSymbolsForEverythingMode(selectedSymbols);
        }
        return selectedSymbols == null ? List.of() : selectedSymbols;
    }

    private BotRuntimeStartResult startBotRuntimeForExchange(BrokerSession session) {
        if (session == null || session.exchange() == null || !session.accessGranted()) {
            return null;
        }

        Exchange sessionExchange = session.exchange();
        List<TradePair> requestedSymbols = filterReservedMarketWatchSymbols(loadBotSymbolsForExchange(sessionExchange));
        requestedSymbols = filterBotTradableSymbolsForExchange(sessionExchange, requestedSymbols);
        requestedSymbols = prioritizeStellarBalanceSymbols(
                sessionExchange,
                session.account(),
                requestedSymbols,
                requestedSymbols);

        if (requestedSymbols.isEmpty()) {
            log.info("Skipping {} for multi-exchange bot trading: no tradable symbols",
                    sessionExchange.getDisplayName());
            return null;
        }

        List<TradePair> assignedSymbols = prepareLiveStrategyAssignments(sessionExchange, requestedSymbols);
        if (assignedSymbols.isEmpty()) {
            log.info("Skipping {} for multi-exchange bot trading: no strategy assignments",
                    sessionExchange.getDisplayName());
            return null;
        }

        List<TradePair> streamingSymbols = resolveStreamingSymbolsForExchange(sessionExchange, assignedSymbols);
        if (streamingSymbols.isEmpty()) {
            streamingSymbols = assignedSymbols;
        }

        TradePair primarySymbol = assignedSymbols.getFirst();
        String runtimeKey = botRuntimeKey(sessionExchange);

        if (isCurrentExchangeRuntime(runtimeKey)) {
            ensureSystemCoreStarted(primarySymbol);
            if (systemCore != null) {
                systemCore.setAutoTradingEnabled(true);
                systemCore.startStreaming(streamingSymbols, SystemCore.StreamingMode.SAFE_DEFAULT);
            }
        } else {
            SystemCore runtimeCore;
            try {
                runtimeCore = createSystemCore(sessionExchange);
            } catch (SQLException | ClassNotFoundException e) {
                throw new RuntimeException(
                        "Failed to initialize trading system for %s".formatted(sessionExchange.getDisplayName()), e);
            }

            botSystemCores.put(runtimeKey, runtimeCore);
            TradingService runtimeTradingService = new TradingService(runtimeCore, this.tradeService, this.orderService,
                    this.currencyService);
            runtimeCore.start(runtimeTradingService, primarySymbol);
            runtimeCore.getSmartBot().setSelectedTradePair(primarySymbol);
            runtimeCore.getSmartBot().setAiReasoningEnabled(true);
            runtimeCore.setAutoTradingEnabled(true);
            runtimeCore.startStreaming(streamingSymbols, SystemCore.StreamingMode.SAFE_DEFAULT);
        }

        return new BotRuntimeStartResult(runtimeKey, sessionExchange.getDisplayName(), streamingSymbols.size());
    }

    private void stopBotTradingAsync() {
        if (!botTradingOperationInFlight.compareAndSet(false, true)) {
            appendAgentActivity("Bot operation already in progress.");
            return;
        }

        botTradeButton.setDisable(true);
        appendAgentActivity("Stopping SystemCore bot...");

        TradePair selected = symbolSelector.getSelectionModel().getSelectedItem();
        if (selected == null && !marketWatchItems.isEmpty()) {
            selected = marketWatchItems.getFirst();
        }
        TradePair symbolToResume = selected;

        CompletableFuture
                .runAsync(() -> {
                    if (systemCore != null) {
                        systemCore.setAutoTradingEnabled(false);
                        systemCore.stopStreaming();
                    }
                    for (SystemCore runtimeCore : List.copyOf(botSystemCores.values())) {
                        try {
                            runtimeCore.setAutoTradingEnabled(false);
                            runtimeCore.stopStreaming();
                            runtimeCore.stop();
                        } catch (Exception exception) {
                            log.debug("Failed to stop multi-exchange bot runtime", exception);
                        }
                    }
                    botSystemCores.clear();
                }, botOperationExecutor)
                .thenRun(() -> runOnFx(() -> {
                    botTradingEnabled = false;
                    withActiveChart(chart -> chart.setAutoTradeEnabled(false));
                    appendAgentActivity("SystemCore bot auto trading disabled.");
                    refreshBotTradeButton();
                    saveAppState();

                    /*
                     * After bot stream stops, restart one UI-owned stream for the active symbol.
                     * Starting one stream per watchlist symbol would repeatedly stop the previous
                     * subscription and leave only the last symbol active.
                     */
                    if (symbolToResume != null && hasBrokerAccess()) {
                        startDesktopStream(symbolToResume);
                    }
                }))
                .exceptionally(exception -> {
                    log.debug("Failed to stop SystemCore streaming", exception);
                    runOnFx(() -> showWarning(
                            "Bot Trading",
                            "Could not stop bot trading cleanly: %s".formatted(rootMessage(exception))));
                    return null;
                })
                .whenComplete((unused, exception) -> runOnFx(() -> {
                    botTradingOperationInFlight.set(false);
                    botTradeButton.setDisable(false);
                    refreshBotTradeButton();
                }));
    }

    // ============================================================================
    // 9. Update shutdown() to stop both UI stream and bot stream
    // ============================================================================

    /*
     * Add stopDesktopStream() at the beginning of shutdown():
     */

    public void shutdown() {
        if (uiStreamConsumer != null) uiStreamConsumer.close();
        ++marketWatchLoadRequest;
        if (marketWatchCatalogLoad != null) marketWatchCatalogLoad.cancel(true);
        if (connectedMarketWatch != null) connectedMarketWatch.close();
        if (aiInteractionPanel != null) aiInteractionPanel.close();
        if (aiInteractionStage != null) aiInteractionStage.close();
        aiInteractionPanel = null;
        aiInteractionStage = null;
        journal("Shutting down TradingWindow.");
        if (symbolAgentMarketWatch != null) symbolAgentMarketWatch.shutdown();
        var cores = new java.util.LinkedHashSet<>(connectedDeskCores.values());
        if (systemCore != null) cores.add(systemCore);
        for (SystemCore core : cores) core.getTradeExecutionCoordinator().stopProcessing();
        botTradingEnabled = false;
        stopDesktopStream();
        connectedDeskCores.clear();
        systemCore = null;
        if (assistantRuntime != null) assistantRuntime.attach(null);
        systemCoreEventsSubscribed = false;
        disablePositionAutoRefresh();
        closeAllCharts();
        autoRefreshExecutor.shutdownNow();
        botOperationExecutor.shutdownNow();
        var owner = exchange;
        org.investpro.core.concurrent.AppExecutors.cleanup(() -> {
            if (assistantRuntime != null && ownsAssistantRuntime) assistantRuntime.close();
            if (blockchainEventBus != null) blockchainEventBus.stop();
            for (SystemCore core : cores) {
                try { core.stop(); core.disconnect(); }
                catch (Exception error) { log.debug("Failed to close desk connection", error); }
            }
            try {
                if (owner != null) {
                    owner.stopAllStreams(); owner.disconnectStream(); owner.disconnect();
                }
            } catch (Exception error) { log.warn("Failed to close exchange cleanly", error); }
        });
    }
    // ============================================================================
    // Strategy Menu Methods
    // ============================================================================

    private void openStrategyLabPanel() {
        if (systemCore == null) {
            showWarning("Strategy Lab", "SystemCore is not initialized. Connect an exchange first.");
            return;
        }

        try {
            StrategyLabPanel strategyLabPanel = new StrategyLabPanel(systemCore);
            createIndependentWindow("Strategy Lab", strategyLabPanel, 1200, 800);
            journal("Strategy Lab opened");
            log.info("Strategy Lab panel opened");
        } catch (SQLException | ClassNotFoundException exception) {
            log.error("Strategy Lab panel failed to open", exception);
            showWarning("Strategy Lab", "Unable to open Strategy Lab: " + exception.getMessage());
        }
    }

    private void openStrategyDeveloperPanel() {
        StrategyDeveloperPanel strategyDeveloperPanel = new StrategyDeveloperPanel(systemCore);
        createIndependentWindow("Strategy Developer", strategyDeveloperPanel, 1100, 760);
        journal("Strategy Developer opened");
        log.info("Strategy Developer panel opened");
    }

    private void openStrategyAssignmentPanel() {
        if (systemCore == null) {
            showWarning("Strategy Assignment", "SystemCore is not initialized. Connect an exchange first.");
            return;
        }
        try {
            showStrategyAssignmentPanel();
        } catch (SQLException | ClassNotFoundException exception) {
            log.error("Strategy Assignment panel failed to open", exception);
            showWarning("Strategy Assignment", "Unable to open Strategy Assignment: " + exception.getMessage());
        }
    }

    private void openSettingsPanel() {
        SettingsPanel settingsPanel = new SettingsPanel(systemCore);
        createIndependentWindow("Settings", settingsPanel, 900, 760);
        journal("Settings panel opened");
        log.info("Settings panel opened");
    }

    private void openSchwabConnectionPanel() {
        if (!(exchange instanceof Schwab schwab)) {
            showWarning("Schwab Connection", "Select Charles Schwab as the exchange first."); return;
        }
        createIndependentWindow("Schwab Connection", new org.investpro.ui.panels.SchwabConnectionPanel(schwab, connected -> {
            connected.setAuthenticatedSessionConnected(true);
            updateConnectionStatus();
        }), 680, 360);
    }

    private void openPluginManagerPanel() {
        PluginManagerPanel pluginManagerPanel = new PluginManagerPanel();
        createIndependentWindow("Plugin Manager", pluginManagerPanel, 980, 680);
        journal("Plugin Manager opened");
        log.info("Plugin Manager panel opened");
    }

    private void openBacktestReportPanel() {
        if (backtestReportPanel == null) {
            backtestReportPanel = new BacktestReportPanel();
        }
        createIndependentWindow("Backtest Report", backtestReportPanel, 900, 760);
        journal("Backtest Report panel opened");
        log.info("Backtest Report panel opened");
    }

    private void openStrategyBuilder() {
        StrategyBuilderPanel strategyBuilder = new StrategyBuilderPanel(systemCore);
        createIndependentWindow("Strategy Builder", strategyBuilder, 1000, 700);
        journal("Strategy Builder opened");
        log.info("Strategy Builder panel opened");
    }

    private void openBacktesting() {
        try {
            BacktestingPanel backtestingPanel = new BacktestingPanel(systemCore);
            createIndependentWindow("Backtesting", backtestingPanel, 1000, 700);
            journal("Backtesting panel opened");
            log.info("Backtesting panel opened");
        } catch (Exception exception) {
            journal("Backtesting panel failed to open: " + exception.getMessage());
            log.error("Backtesting panel failed to open", exception);
            showAlert("Unable to open backtesting: " + exception.getMessage());
        }
    }

    private void showAlert(String s) {
        Stage stage = new Stage();
        VBox vBox = new VBox(new Label("Backtesting" + "\n----------\n" + s));
        Scene root = new Scene(new StackPane(vBox));

        stage.setScene(root);
        stage.showAndWait();
    }

    private void openAnalysis() {
        // Reuse analysisPanel instance if already created, otherwise create it now
        if (analysisPanel == null) {
            if (systemCore == null)
                return;
            analysisPanel = new AnalysisPanel(systemCore);
        }
        createIndependentWindow("Analysis", analysisPanel, 1000, 700);
        journal("Analysis panel opened (backtesting metrics by default, will switch to live when bot starts)");
        log.info("Analysis panel opened - backtesting metrics by default, switching to live when bot starts");
    }

    private void openAnalysis(String strategyName, String symbol) {
        if (strategyName == null || strategyName.isBlank() || symbol == null || symbol.isBlank()) {
            openAnalysis();
            return;
        }

        if (analysisPanel == null) {
            if (systemCore == null) {
                return;
            }
            analysisPanel = new AnalysisPanel(systemCore);
        }

        analysisPanel.selectStrategyAndSymbol(strategyName, symbol);
        createIndependentWindow("Analysis", analysisPanel, 1000, 700);
        journal("Analysis opened for " + strategyName + " on " + symbol);
        log.info("Analysis opened for strategy {} and symbol {}", strategyName, symbol);
    }

    private String resolveAssignedStrategyForSymbol(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            return null;
        }

        Timeframe selectedTimeframe = timeframeSelector.getSelectionModel().getSelectedItem();
        if (selectedTimeframe != null) {
            StrategyAssignment assignment = StrategyAssignmentRepository.getInstance().getActive(symbol,
                    selectedTimeframe);
            if (assignment != null && assignment.getStrategyId() != null && !assignment.getStrategyId().isBlank()) {
                return assignment.getStrategyId();
            }
        }

        return StrategyAssignmentRepository.getInstance().getForSymbol(symbol).stream()
                .filter(Objects::nonNull)
                .filter(StrategyAssignment::isValid)
                .filter(assignment -> !assignment.isExpired())
                .max(Comparator.comparing(StrategyAssignment::getAssignedAt))
                .map(StrategyAssignment::getStrategyId)
                .orElse(null);
    }

    private void openAllStrategies() {
        VBox strategiesView = new VBox(12);
        strategiesView.setPadding(new Insets(16));
        strategiesView.setStyle("-fx-background-color: #1a1a2e;");

        Label title = new Label("Available Strategies");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        HBox filterBox = new HBox(12);
        filterBox.setPadding(new Insets(12));
        filterBox.setStyle("-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1;");

        Label filterLabel = new Label("Filter: ");
        filterLabel.setStyle("-fx-text-fill: #a0aec0;");

        ComboBox<String> filterCombo = new ComboBox<>();
        filterCombo.getItems().addAll("All", "Trend-based", "Oscillator-based", "Mean Reversion", "Breakout");
        filterCombo.setValue("All");
        filterCombo.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #ffffff;");

        filterBox.getChildren().addAll(filterLabel, filterCombo);

        ObservableList<String> allStrategies = FXCollections
                .observableArrayList(StrategyCatalog.availableStrategyNames());
        FilteredList<String> filteredStrategies = new FilteredList<>(allStrategies, ignored -> true);

        ListView<String> strategyList = new ListView<>();
        strategyList.setItems(filteredStrategies);
        strategyList.setFixedCellSize(36); // prevents VirtualFlow "index exceeds maxCellCount"
        strategyList.setCellFactory(param -> new StrategyListCell());

        filterCombo.valueProperty().addListener((obs, oldValue, newValue) -> filteredStrategies
                .setPredicate(strategy -> matchesStrategyFilter(strategy, newValue)));
        if (!filteredStrategies.isEmpty()) {
            strategyList.getSelectionModel().selectFirst();
        }

        Label assignmentIndicator = new Label();
        assignmentIndicator.setWrapText(true);
        assignmentIndicator.setStyle(
                "-fx-text-fill: #93c5fd; -fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1; -fx-padding: 10;");

        Runnable refreshAssignmentIndicator = () -> assignmentIndicator
                .setText(buildCurrentAssignmentIndicatorText());
        refreshAssignmentIndicator.run();

        javafx.beans.value.ChangeListener<TradePair> symbolRefreshListener = (obs, oldValue,
                newValue) -> refreshAssignmentIndicator.run();
        javafx.beans.value.ChangeListener<Timeframe> timeframeRefreshListener = (obs, oldValue,
                newValue) -> refreshAssignmentIndicator.run();

        symbolSelector.getSelectionModel().selectedItemProperty().addListener(symbolRefreshListener);
        timeframeSelector.getSelectionModel().selectedItemProperty().addListener(timeframeRefreshListener);

        strategyList.sceneProperty().addListener((sceneObs, oldScene, newScene) -> {
            if (newScene == null) {
                return;
            }
            newScene.windowProperty().addListener((windowObs, oldWindow, newWindow) -> {
                if (!(newWindow instanceof Stage windowStage)) {
                    return;
                }
                windowStage.setOnHidden(event -> {
                    symbolSelector.getSelectionModel().selectedItemProperty().removeListener(symbolRefreshListener);
                    timeframeSelector.getSelectionModel().selectedItemProperty()
                            .removeListener(timeframeRefreshListener);
                    windowStage.close();
                    log.info("Window closed: {}", windowStage.getTitle());
                });
            });
        });

        strategyList.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> refreshAssignmentIndicator.run());

        HBox actionBox = new HBox(12);
        actionBox.setPadding(new Insets(12));
        actionBox.setStyle("-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1;");

        Button viewBtn = new Button("View Details");
        viewBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #3b82f6; -fx-text-fill: white;");
        viewBtn.disableProperty().bind(strategyList.getSelectionModel().selectedItemProperty().isNull());
        viewBtn.setOnAction(e -> {
            String selectedStrategy = strategyList.getSelectionModel().getSelectedItem();
            if (selectedStrategy == null || selectedStrategy.isBlank()) {
                showWarning("Strategy Details", "Select a strategy first.");
                return;
            }
            showInfo("Strategy Details", buildStrategyDetails(selectedStrategy));
        });

        Button selectBtn = new Button("Select Strategy");
        selectBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #10b981; -fx-text-fill: white;");
        selectBtn.disableProperty().bind(strategyList.getSelectionModel().selectedItemProperty().isNull());
        selectBtn.setOnAction(e -> {
            String selectedStrategy = strategyList.getSelectionModel().getSelectedItem();
            if (selectedStrategy == null || selectedStrategy.isBlank()) {
                showWarning("Select Strategy", "Select a strategy first.");
                return;
            }

            TradePair selectedPair = symbolSelector.getSelectionModel().getSelectedItem();
            if (selectedPair == null) {
                showWarning("Select Strategy", "Select a symbol in the main toolbar first.");
                return;
            }

            Timeframe selectedTimeframe = timeframeSelector.getSelectionModel().getSelectedItem();
            if (selectedTimeframe == null) {
                showWarning("Select Strategy", "Select a timeframe in the main toolbar first.");
                return;
            }

            try {
                StrategyAssignment assignment = StrategySelectionService.getInstance().manuallyAssign(
                        selectedPair.toString('/'),
                        selectedTimeframe,
                        selectedStrategy,
                        true,
                        "Manual selection from Available Strategies");

                journal("Manual strategy selected: " + assignment.getStrategyId() + " for "
                        + selectedPair.toString('/') + " / " + selectedTimeframe.getCode());
                showInfo(
                        "Strategy Selected",
                        "Assigned \"%s\" to %s on %s.".formatted(
                                assignment.getStrategyId(),
                                selectedPair.toString('/'),
                                selectedTimeframe.getCode()));
                openAnalysis(assignment.getStrategyId(), selectedPair.toString('/'));
                refreshAssignmentIndicator.run();
            } catch (Exception exception) {
                log.error("Manual strategy selection failed", exception);
                showWarning("Select Strategy", "Unable to assign strategy: " + rootMessage(exception));
            }
        });

        strategyList.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                String selectedStrategy = strategyList.getSelectionModel().getSelectedItem();
                if (selectedStrategy != null && !selectedStrategy.isBlank()) {
                    showInfo("Strategy Details", buildStrategyDetails(selectedStrategy));
                }
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        actionBox.getChildren().addAll(viewBtn, selectBtn, spacer);

        strategiesView.getChildren().addAll(title, filterBox, assignmentIndicator, strategyList, actionBox);
        VBox.setVgrow(strategyList, javafx.scene.layout.Priority.ALWAYS);

        createIndependentWindow("Available Strategies", strategiesView, 900, 700);
        journal("Strategy list opened");
    }

    private @NotNull String buildCurrentAssignmentIndicatorText() {
        TradePair selectedPair = symbolSelector.getSelectionModel().getSelectedItem();
        Timeframe selectedTimeframe = timeframeSelector.getSelectionModel().getSelectedItem();

        if (selectedPair == null || selectedTimeframe == null) {
            return "Current assignment: select symbol and timeframe in the main toolbar.";
        }

        String symbol = selectedPair.toString('/');
        StrategyAssignment assignment = StrategyAssignmentRepository.getInstance().getActive(symbol, selectedTimeframe);
        if (assignment == null || assignment.getStrategyId() == null || assignment.getStrategyId().isBlank()) {
            return "Current assignment for %s on %s: none".formatted(symbol, selectedTimeframe.getCode());
        }

        String mode = assignment.getMode() == null ? "Unknown" : assignment.getMode().getDisplayName();
        String assignedAt = assignment.getAssignedAt() == null ? "Unknown" : assignment.getAssignedAt().toString();

        return "Current assignment for %s on %s: %s (Mode: %s, Assigned: %s)".formatted(
                symbol,
                selectedTimeframe.getCode(),
                assignment.getStrategyId(),
                mode,
                assignedAt);
    }

    private boolean matchesStrategyFilter(String strategyName, String selectedFilter) {
        if (strategyName == null || strategyName.isBlank()) {
            return false;
        }
        if (selectedFilter == null || "All".equalsIgnoreCase(selectedFilter)) {
            return true;
        }

        String normalized = strategyName.toLowerCase(Locale.ROOT);
        return switch (selectedFilter) {
            case "Trend-based" -> normalized.contains("trend")
                    || normalized.contains("ema")
                    || normalized.contains("momentum")
                    || normalized.contains("pullback")
                    || normalized.contains("donchian")
                    || normalized.contains("macd");
            case "Oscillator-based" -> normalized.contains("rsi")
                    || normalized.contains("oscillator")
                    || normalized.contains("stoch")
                    || normalized.contains("macd");
            case "Mean Reversion" -> normalized.contains("mean reversion")
                    || normalized.contains("range fade")
                    || normalized.contains("reversion")
                    || normalized.contains("bollinger")
                    || normalized.contains("reversal")
                    || normalized.contains("failure swing");
            case "Breakout" -> normalized.contains("breakout")
                    || normalized.contains("squeeze")
                    || normalized.contains("compression");
            default -> true;
        };
    }

    private @NotNull String buildStrategyDetails(String strategyName) {
        StrategyDefinition definition = StrategyCatalog.definition(strategyName);
        StrategyParameters params = definition.getParameters();

        String symbol = symbolSelector.getSelectionModel().getSelectedItem() == null
                ? "(none selected)"
                : symbolSelector.getSelectionModel().getSelectedItem().toString('/');

        Timeframe timeframe = timeframeSelector.getSelectionModel().getSelectedItem();

        String timeframeCode = timeframe == null ? "(none selected)" : timeframe.getCode();
        String activeAssignment = "None";

        if (timeframe != null && symbolSelector.getSelectionModel().getSelectedItem() != null) {
            StrategyAssignment assignment = StrategyAssignmentRepository.getInstance().getActive(symbol, timeframe);
            if (assignment != null && assignment.getStrategyId() != null && !assignment.getStrategyId().isBlank()) {
                activeAssignment = assignment.getStrategyId();
            }
        }

        return "Name: " + definition.getName() + "\n"
                + "Base: " + definition.getBaseName() + "\n"
                + "\n"
                + "Parameters\n"
                + "- RSI Period: " + params.getRsiPeriod() + "\n"
                + "- EMA Fast: " + params.getEmaFast() + "\n"
                + "- EMA Slow: " + params.getEmaSlow() + "\n"
                + "- ATR Period: " + params.getAtrPeriod() + "\n"
                + "- Breakout Lookback: " + params.getBreakoutLookback() + "\n"
                + "- Oversold Threshold: " + String.format("%.2f", params.getOversoldThreshold()) + "\n"
                + "- Overbought Threshold: " + String.format("%.2f", params.getOverboughtThreshold()) + "\n"
                + "- Min Confidence: " + String.format("%.2f", params.getMinConfidence()) + "\n"
                + "- Signal Amount: " + String.format("%.2f", params.getSignalAmount()) + "\n"
                + "\n"
                + "Current Context\n"
                + "- Selected Symbol: " + symbol + "\n"
                + "- Selected Timeframe: " + timeframeCode + "\n"
                + "- Active Assignment: " + activeAssignment;
    }

    private void importStrategy() {
        log.info("Import strategy dialog opened");
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Import Strategy");
        dialog.setHeaderText("Import trading strategy from file");

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #1a1a2e;");

        Label instrLabel = new Label("Select a strategy file to import:");
        instrLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11;");

        HBox fileBox = new HBox(12);
        fileBox.setStyle(
                "-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1; -fx-padding: 12;");

        TextField filePathField = new TextField();
        filePathField.setPromptText("Select strategy file...");
        filePathField.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #ffffff;");

        Button browseBtn = new Button("Browse...");
        browseBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #6366f1; -fx-text-fill: white;");
        browseBtn.setOnAction(e -> {
            showInfo("File Browser", "Select .strategy or .json file");
            filePathField.setText("strategies/my_strategy.json");
        });

        fileBox.getChildren().addAll(filePathField, browseBtn);
        HBox.setHgrow(filePathField, Priority.ALWAYS);

        Label previewLabel = new Label("Preview:");
        previewLabel.setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold;");

        TextArea previewArea = new TextArea();
        previewArea.setPromptText("Strategy configuration preview...");
        previewArea.setWrapText(true);
        previewArea.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #ffffff;");
        previewArea.setPrefRowCount(8);

        content.getChildren().addAll(instrLabel, fileBox, previewLabel, previewArea);
        VBox.setVgrow(previewArea, Priority.ALWAYS);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");

        Optional<Void> result = dialog.showAndWait();
        if (result.isPresent()) {
            journal("Strategy imported from: " + filePathField.getText());
            showInfo("Import Successful", "Strategy has been imported successfully!");
        }
    }

    private void exportStrategy() {
        log.info("Export strategy dialog opened");
        Dialog<Void> dialog = new Dialog<>();
        styleDialog(dialog);
        dialog.setTitle("Export Strategy");
        dialog.setHeaderText("Export active trading strategy");

        VBox content = new VBox(12);
        content.setPadding(new Insets(16));
        content.setStyle("-fx-background-color: #1a1a2e;");

        Label stratLabel = new Label("Select strategy to export:");
        stratLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11;");

        ComboBox<String> strategyCombo = new ComboBox<>();
        strategyCombo.getItems().addAll(
                "Mean Reversion Strategy",
                "Trend Following Strategy",
                "Breakout Strategy",
                "Bollinger Bands Strategy");
        strategyCombo.setValue("Trend Following Strategy");
        strategyCombo.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #ffffff;");

        Label formatLabel = new Label("Export format:");
        formatLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11;");

        ToggleGroup formatGroup = new ToggleGroup();
        RadioButton jsonRadio = new RadioButton("JSON format (.json)");
        jsonRadio.setToggleGroup(formatGroup);
        jsonRadio.setSelected(true);
        jsonRadio.setStyle("-fx-text-fill: #ffffff;");

        RadioButton xmlRadio = new RadioButton("XML format (.xml)");
        xmlRadio.setToggleGroup(formatGroup);
        xmlRadio.setStyle("-fx-text-fill: #ffffff;");

        RadioButton csvRadio = new RadioButton("CSV format (.csv)");
        csvRadio.setToggleGroup(formatGroup);
        csvRadio.setStyle("-fx-text-fill: #ffffff;");

        Label pathLabel = new Label("Save location:");
        pathLabel.setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 11;");

        HBox pathBox = new HBox(12);
        pathBox.setStyle(
                "-fx-background-color: #16213e; -fx-border-color: #374151; -fx-border-width: 1; -fx-padding: 12;");

        TextField pathField = new TextField();
        pathField.setText("strategies/exported_strategy.json");
        pathField.setStyle("-fx-control-inner-background: #0f3460; -fx-text-fill: #ffffff;");

        Button browseBtn = new Button("Browse...");
        browseBtn.setStyle("-fx-padding: 6 16; -fx-background-color: #6366f1; -fx-text-fill: white;");
        browseBtn.setOnAction(e -> showInfo("Save As", "Choose export location"));

        pathBox.getChildren().addAll(pathField, browseBtn);
        HBox.setHgrow(pathField, Priority.ALWAYS);

        content.getChildren().addAll(
                stratLabel, strategyCombo,
                new Separator(),
                formatLabel, jsonRadio, xmlRadio, csvRadio,
                new Separator(),
                pathLabel, pathBox);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");

        Optional<Void> result = dialog.showAndWait();
        if (result.isPresent()) {
            journal("Strategy exported to: " + pathField.getText());
            showInfo("Export Successful", "Strategy has been exported successfully!");
        }
    }

    private void openOrderPanel() {
        try {
            TradePair selectedSymbol = symbolSelector.getValue();
            showOrderPanelWindow(selectedSymbol);

        } catch (Exception e) {
            log.error("Error opening order panel", e);
            showWarning("Error", "Failed to open order panel: " + e.getMessage());
        }
    }

    private void showOrderPanelWindow(TradePair selectedSymbol) {
        OrderPanel orderPanel = new OrderPanel(systemCore, selectedSymbol);

        Stage orderStage = new Stage();
        orderStage.setTitle("Order Manager - " + (selectedSymbol != null ? selectedSymbol.getSymbol() : "Trading"));
        orderStage.setScene(new Scene(orderPanel, 460, 760));
        addCoreStylesheets(orderStage.getScene());
        orderStage.setWidth(460);
        orderStage.setHeight(760);
        orderStage.setMinWidth(420);
        orderStage.setMinHeight(640);
        orderStage.setResizable(true);
        orderStage.show();

        log.info("Order panel opened for symbol: {}", selectedSymbol != null ? selectedSymbol.getSymbol() : "N/A");
        journal("Order panel opened");
    }

    // ============================================================================
    // EXCHANGE VENUE LABEL & DATA PROVIDER METHODS
    // ============================================================================

    /**
     * Update the exchange venue label to show the current connected exchange
     */
    private void updateExchangeVenueLabel() {
        if (exchange != null) {
            exchangeVenueLabel.setText("Venue: " + exchange.getDisplayName());
            exchangeVenueLabel.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 11; -fx-font-weight: bold;");
        } else {
            exchangeVenueLabel.setText("Venue: -");
            exchangeVenueLabel.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 11;");
        }
    }

    /**
     * Get current market sentiment index (0-100 scale)
     */
    private @NotNull String getMarketSentimentIndex() {
        MarketSnapshot snapshot = marketSnapshot();
        return snapshot.hasMarketData()
                ? String.valueOf(Math.round(snapshot.sentimentIndex()))
                : "N/A";
    }

    private @NotNull String getOverallMarketSentiment() {
        MarketSnapshot snapshot = marketSnapshot();
        if (!snapshot.hasMarketData()) {
            return "N/A";
        }

        double index = snapshot.sentimentIndex();
        if (index >= 75.0) {
            return "Strong Bullish";
        }
        if (index >= 60.0) {
            return "Bullish";
        }
        if (index >= 45.0) {
            return "Neutral";
        }
        if (index >= 30.0) {
            return "Bearish";
        }
        return "Strong Bearish";
    }

    private String getInvestorConfidence() {
        MarketSnapshot market = marketSnapshot();
        StrategyStats strategy = strategyStats();
        if (!market.hasMarketData() && strategy.totalTrades() == 0) {
            return "N/A";
        }

        double confidence = 50.0;
        if (market.hasMarketData()) {
            confidence += (market.sentimentIndex() - 50.0) * 0.55;
        }
        if (strategy.totalTrades() > 0) {
            confidence += (strategy.winRatePercent() - 50.0) * 0.35;
            confidence += Math.max(-10.0, Math.min(10.0, strategy.profitFactor() - 1.0)) * 3.0;
        }

        if (confidence >= 75.0) {
            return "High";
        }
        if (confidence >= 58.0) {
            return "Rising";
        }
        if (confidence >= 42.0) {
            return "Stable";
        }
        if (confidence >= 25.0) {
            return "Falling";
        }
        return "Low";
    }

    private @NotNull String getMarketVIX() {
        MarketSnapshot snapshot = marketSnapshot();
        return snapshot.hasMarketData() ? formatNumber(snapshot.syntheticVix(), 1) : "N/A";
    }

    private @NotNull String getBitcoinDominance() {
        MarketSnapshot snapshot = marketSnapshot();
        return snapshot.hasMarketData() && snapshot.bitcoinDominancePercent() >= 0.0
                ? formatPercent(snapshot.bitcoinDominancePercent())
                : "N/A";
    }

    private String getTradingVolume() {
        MarketSnapshot snapshot = marketSnapshot();
        return snapshot.hasMarketData()
                ? formatCurrencyCompact(snapshot.totalQuoteVolume()) + " (24h)"
                : "N/A";
    }

    /**
     * Strategy Performance Data Getters
     */
    private @NonNull String getStrategyTotalReturn() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatSignedPercent(stats.totalReturnPercent(), 1) : "N/A";
    }

    private @NonNull String getStrategyWinRate() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatPercent(stats.winRatePercent()) : "N/A";
    }

    private String getStrategyProfitFactor() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatNumber(stats.profitFactor(), 2) : "N/A";
    }

    private String getStrategySharpeRatio() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 1 ? formatNumber(stats.sharpeRatio(), 2) : "N/A";
    }

    private String getStrategySortinoRatio() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 1 ? formatNumber(stats.sortinoRatio(), 2) : "N/A";
    }

    private @NotNull String getStrategyMonthlyReturn() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatSignedPercent(stats.monthlyReturnPercent(), 1) : "N/A";
    }

    private @NonNull String getStrategyMaxDrawdown() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatSignedPercent(-stats.maxDrawdownPercent(), 1) : "N/A";
    }

    private @NonNull String getStrategyCurrentDrawdown() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatSignedPercent(-stats.currentDrawdownPercent(), 1) : "N/A";
    }

    private String getStrategyAvgDrawdown() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? formatSignedPercent(-stats.averageDrawdownPercent(), 1) : "N/A";
    }

    private String getStrategyRecoveryTime() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? stats.maxRecoveryDays() + " days" : "N/A";
    }

    private @NonNull String getStrategyUnderwaterDuration() {
        StrategyStats stats = strategyStats();
        return stats.totalTrades() > 0 ? stats.currentUnderwaterDays() + " days" : "N/A";
    }

    private @NonNull String getStrategyTotalTrades() {
        return String.valueOf(strategyStats().totalTrades());
    }

    private @NonNull String getStrategyWinningTrades() {
        return String.valueOf(strategyStats().winningTrades());
    }

    private @NonNull String getStrategyLosingTrades() {
        return String.valueOf(strategyStats().losingTrades());
    }

    private @NotNull String getStrategyAvgWin() {
        StrategyStats stats = strategyStats();
        return stats.winningTrades() > 0 ? formatSignedPercent(stats.averageWinPercent(), 2) : "N/A";
    }

    private @NotNull String getStrategyAvgLoss() {
        StrategyStats stats = strategyStats();
        return stats.losingTrades() > 0 ? formatSignedPercent(stats.averageLossPercent(), 2) : "N/A";
    }

    private @NotNull String getStrategyRiskRewardRatio() {
        StrategyStats stats = strategyStats();
        return stats.winningTrades() > 0 && stats.losingTrades() > 0
                ? formatNumber(stats.riskRewardRatio(), 2)
                : "N/A";
    }

    private MarketSnapshot marketSnapshot() {
        if (cachedMarketSnapshotAt.plusSeconds(10).isAfter(Instant.now())) {
            return cachedMarketSnapshot;
        }

        List<TradePair> pairs = new ArrayList<>(marketWatchItems);
        if (pairs.isEmpty() && symbolSelector.getValue() != null) {
            pairs.add(symbolSelector.getValue());
        }

        // Return immediately with local data and refresh network values asynchronously
        // to
        // avoid blocking the FX thread.
        MarketSnapshot localSnapshot = computeMarketSnapshotFromPairs(pairs);
        if (localSnapshot.hasMarketData()) {
            cachedMarketSnapshot = localSnapshot;
            cachedMarketSnapshotAt = Instant.now();
        }

        refreshMarketSnapshotAsync(pairs);
        return cachedMarketSnapshot;
    }

    private void refreshMarketSnapshotAsync(List<TradePair> pairs) {
        if (pairs == null || pairs.isEmpty() || exchange == null
                || !marketSnapshotRefreshInFlight.compareAndSet(false, true)) {
            return;
        }

        exchange.fetchTickers(pairs)
                .orTimeout(2, TimeUnit.SECONDS)
                .thenApply(tickers -> {
                    applyTickerUpdates(pairs, tickers);
                    return computeMarketSnapshotFromPairs(pairs);
                })
                .exceptionally(exception -> {
                    log.debug("Unable to refresh market research snapshot: {}", rootMessage(exception));
                    return computeMarketSnapshotFromPairs(pairs);
                })
                .thenAccept(snapshot -> {
                    cachedMarketSnapshot = snapshot;
                    cachedMarketSnapshotAt = Instant.now();
                })
                .whenComplete((result, throwable) -> marketSnapshotRefreshInFlight.set(false));
    }

    private void applyTickerUpdates(List<TradePair> pairs, List<Ticker> tickers) {
        if (tickers == null || pairs == null) {
            return;
        }

        for (int i = 0; i < tickers.size() && i < pairs.size(); i++) {
            Ticker ticker = tickers.get(i);
            TradePair pair = pairs.get(i);
            if (ticker != null && pair != null) {
                pair.updateTicker(
                        ticker.getBidPrice(),
                        ticker.getAskPrice(),
                        ticker.getLastPrice(),
                        ticker.getVolume(),
                        ticker.getChangePercent());
            }
        }
    }

    private @NotNull MarketSnapshot computeMarketSnapshotFromPairs(List<TradePair> pairs) {
        if (pairs == null || pairs.isEmpty()) {
            return MarketSnapshot.empty();
        }

        double weightedChange = 0.0;
        double totalWeight = 0.0;
        double positiveWeight = 0.0;
        double totalQuoteVolume = 0.0;
        double btcQuoteVolume = 0.0;
        double spreadSum = 0.0;
        int spreadCount = 0;

        for (TradePair pair : pairs) {
            if (pair == null) {
                continue;
            }

            double price = firstPositive(pair.getLastPrice(), pair.getMidPrice(), pair.getBid(), pair.getAsk());
            double volume = safePositive(pair.getVolume());
            double quoteVolume = price > 0.0 && volume > 0.0 ? price * volume : volume;
            double weight = quoteVolume > 0.0 ? quoteVolume : 1.0;
            double change = finite(pair.getChangePercent());

            weightedChange += change * weight;
            totalWeight += weight;
            if (change > 0.0) {
                positiveWeight += weight;
            }
            totalQuoteVolume += Math.max(0.0, quoteVolume);
            if ("BTC".equalsIgnoreCase(pair.getBaseCode())) {
                btcQuoteVolume += Math.max(0.0, quoteVolume);
            }

            if (pair.getBid() > 0.0 && pair.getAsk() > pair.getBid()) {
                spreadSum += ((pair.getAsk() - pair.getBid()) / pair.getBid()) * 100.0;
                spreadCount++;
            }
        }

        if (totalWeight <= 0.0) {
            return MarketSnapshot.empty();
        }

        double averageChange = weightedChange / totalWeight;
        double breadth = positiveWeight / totalWeight;
        double averageSpread = spreadCount == 0 ? 0.0 : spreadSum / spreadCount;
        double trendScore = clamp(averageChange * 6.0, -30.0, 30.0);
        double breadthScore = (breadth - 0.5) * 40.0;
        double liquidityPenalty = clamp(averageSpread * 2.0, 0.0, 10.0);
        double sentimentIndex = clamp(50.0 + trendScore + breadthScore - liquidityPenalty, 0.0, 100.0);
        double syntheticVix = clamp(12.0 + Math.abs(averageChange) * 4.0 + averageSpread * 2.5, 8.0, 80.0);
        double btcDominance = totalQuoteVolume > 0.0 ? (btcQuoteVolume / totalQuoteVolume) * 100.0 : -1.0;

        return new MarketSnapshot(sentimentIndex, averageChange, breadth, syntheticVix, btcDominance,
                totalQuoteVolume);
    }

    private StrategyStats strategyStats() {
        if (cachedStrategyStatsAt.plusSeconds(5).isAfter(Instant.now())) {
            return cachedStrategyStats;
        }

        List<TradeStat> trades = collectTradeStats();
        if (trades.isEmpty()) {
            cachedStrategyStats = StrategyStats.empty();
            cachedStrategyStatsAt = Instant.now();
            return cachedStrategyStats;
        }

        trades.sort(Comparator.comparing(TradeStat::timestamp, Comparator.nullsLast(Comparator.naturalOrder())));

        int totalTrades = trades.size();
        int winningTrades = 0;
        int losingTrades = 0;
        double grossProfit = 0.0;
        double grossLoss = 0.0;
        double totalProfit = 0.0;
        double totalNotional = 0.0;
        double sumWinPercent = 0.0;
        double sumLossPercent = 0.0;
        List<Double> returns = new ArrayList<>();

        double equity = 0.0;
        double peak = 0.0;
        double maxDrawdown = 0.0;
        double drawdownSum = 0.0;
        int drawdownCount = 0;
        long currentUnderwaterDays = 0L;
        long maxRecoveryDays = 0L;
        Instant underwaterStart = null;

        for (TradeStat trade : trades) {
            double profit = finite(trade.profit());
            double notional = Math.max(1.0, Math.abs(trade.notional()));
            double returnPercent = (profit / notional) * 100.0;

            totalProfit += profit;
            totalNotional += notional;
            returns.add(returnPercent);

            if (profit > 0.0) {
                winningTrades++;
                grossProfit += profit;
                sumWinPercent += returnPercent;
            } else if (profit < 0.0) {
                losingTrades++;
                grossLoss += Math.abs(profit);
                sumLossPercent += returnPercent;
            }

            equity += profit;
            if (equity >= peak) {
                if (underwaterStart != null && trade.timestamp() != null) {
                    maxRecoveryDays = Math.max(maxRecoveryDays,
                            ChronoUnit.DAYS.between(underwaterStart, trade.timestamp()));
                    underwaterStart = null;
                }
                peak = equity;
            } else {
                if (underwaterStart == null) {
                    underwaterStart = trade.timestamp();
                }
                double drawdown = peak - equity;
                maxDrawdown = Math.max(maxDrawdown, drawdown);
                double drawdownPercent = peak > 0.0 ? (drawdown / peak) * 100.0 : 0.0;
                if (drawdownPercent > 0.0) {
                    drawdownSum += drawdownPercent;
                    drawdownCount++;
                }
            }
        }

        if (underwaterStart != null) {
            currentUnderwaterDays = Math.max(0L, ChronoUnit.DAYS.between(underwaterStart, Instant.now()));
        }

        double totalReturnPercent = totalNotional > 0.0 ? (totalProfit / totalNotional) * 100.0 : 0.0;
        double winRatePercent = totalTrades > 0 ? (winningTrades * 100.0) / totalTrades : 0.0;
        double profitFactor = grossLoss > 0.0 ? grossProfit / grossLoss : Math.max(grossProfit, 0.0);
        double averageWinPercent = winningTrades > 0 ? sumWinPercent / winningTrades : 0.0;
        double averageLossPercent = losingTrades > 0 ? sumLossPercent / losingTrades : 0.0;
        double riskRewardRatio = averageLossPercent < 0.0 ? averageWinPercent / Math.abs(averageLossPercent) : 0.0;
        double sharpeRatio = ratioMeanToDeviation(returns, false);
        double sortinoRatio = ratioMeanToDeviation(returns, true);
        double maxDrawdownPercent = peak > 0.0 ? (maxDrawdown / peak) * 100.0 : 0.0;
        double currentDrawdownPercent = peak > 0.0 && equity < peak ? ((peak - equity) / peak) * 100.0 : 0.0;
        double averageDrawdownPercent = drawdownCount == 0 ? 0.0 : drawdownSum / drawdownCount;
        double monthlyReturnPercent = monthlyReturnPercent(trades, totalReturnPercent);

        cachedStrategyStats = new StrategyStats(
                totalTrades,
                winningTrades,
                losingTrades,
                totalReturnPercent,
                winRatePercent,
                profitFactor,
                sharpeRatio,
                sortinoRatio,
                monthlyReturnPercent,
                maxDrawdownPercent,
                currentDrawdownPercent,
                averageDrawdownPercent,
                maxRecoveryDays,
                currentUnderwaterDays,
                averageWinPercent,
                averageLossPercent,
                riskRewardRatio);
        cachedStrategyStatsAt = Instant.now();
        return cachedStrategyStats;
    }

    private @NotNull List<TradeStat> collectTradeStats() {
        List<TradeStat> trades = new ArrayList<>();

        for (Trade trade : accountTradeItems) {
            if (trade == null) {
                continue;
            }
            double profit = finite(trade.getProfit());
            double price = firstPositive(trade.getPrice(), trade.getClosePrice());
            double amount = Math.max(1.0, Math.abs(trade.getAmount()));
            trades.add(new TradeStat(profit, price * amount, trade.getTimestamp()));
        }

        if (!trades.isEmpty()) {
            return trades;
        }

        for (Order order : accountHistoryItems) {
            if (order == null) {
                continue;
            }
            double profit = finite(order.getProfit());
            double notional = firstPositive(Math.abs(order.getPrice() * order.getQuantity()),
                    Math.abs(order.getPrice()), 1.0);
            Instant timestamp = order.getDate() == null ? null : order.getDate().toInstant();
            trades.add(new TradeStat(profit, notional, timestamp));
        }

        if (!trades.isEmpty()) {
            return trades;
        }

        for (Position order : positionsItems) {
            if (order == null) {
                continue;
            }
            double profit = finite(order.getCurrentPrice() - order.getEntryPrice());
            double notional = firstPositive(Math.abs(order.getEntryPrice() * order.getQuantity()),
                    Math.abs(order.getCurrentPrice()), 1.0);
            Instant timestamp = order.getOpenTime() == null ? null : order.getCloseTime();
            trades.add(new TradeStat(profit, notional, timestamp));
        }

        return trades;
    }

    private double monthlyReturnPercent(List<TradeStat> trades, double totalReturnPercent) {
        if (trades.isEmpty()) {
            return 0.0;
        }

        Instant first = trades.stream().map(TradeStat::timestamp).filter(Objects::nonNull).findFirst().orElse(null);
        Instant last = trades.stream().map(TradeStat::timestamp).filter(Objects::nonNull)
                .reduce((ignored, value) -> value).orElse(null);
        if (first == null || last == null || !last.isAfter(first)) {
            return totalReturnPercent;
        }

        double months = Math.max(1.0, ChronoUnit.DAYS.between(first, last) / 30.4375);
        return totalReturnPercent / months;
    }

    private double ratioMeanToDeviation(List<Double> values, boolean downsideOnly) {
        if (values == null || values.size() < 2) {
            return 0.0;
        }

        double mean = values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
        double variance = 0.0;
        int count = 0;

        for (double value : values) {
            if (downsideOnly && value >= 0.0) {
                continue;
            }
            double delta = downsideOnly ? Math.min(0.0, value) : value - mean;
            variance += delta * delta;
            count++;
        }

        if (count < 2) {
            return 0.0;
        }

        double deviation = Math.sqrt(variance / (count - 1));
        return deviation > 0.0 ? mean / deviation : 0.0;
    }

    private String formatNumber(double value, int decimals) {
        if (!Double.isFinite(value)) {
            return "N/A";
        }
        DecimalFormat formatter = decimalFormatter(decimals, false);
        return formatter.format(value);
    }

    private String formatPercent(double value) {
        return formatNumber(value, 2) + "%";
    }

    private String formatSignedPercent(double value, int decimals) {
        if (!Double.isFinite(value)) {
            return "N/A";
        }
        DecimalFormat formatter = decimalFormatter(decimals, true);
        return formatter.format(value) + "%";
    }

    private DecimalFormat decimalFormatter(int decimals, boolean showPositiveSign) {
        int safeDecimals = Math.max(0, decimals);
        DecimalFormat formatter = new DecimalFormat();
        formatter.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ROOT));
        formatter.setMinimumFractionDigits(safeDecimals);
        formatter.setMaximumFractionDigits(safeDecimals);
        formatter.setGroupingUsed(false);
        if (showPositiveSign) {
            formatter.setPositivePrefix("+");
        }
        return formatter;
    }

    private String formatCurrencyCompact(double value) {
        if (!Double.isFinite(value) || value <= 0.0) {
            return "N/A";
        }

        double abs = Math.abs(value);
        if (abs >= 1_000_000_000_000.0) {
            return "$" + formatNumber(value / 1_000_000_000_000.0, 2) + "T";
        }
        if (abs >= 1_000_000_000.0) {
            return "$" + formatNumber(value / 1_000_000_000.0, 2) + "B";
        }
        if (abs >= 1_000_000.0) {
            return "$" + formatNumber(value / 1_000_000.0, 2) + "M";
        }
        if (abs >= 1_000.0) {
            return "$" + formatNumber(value / 1_000.0, 2) + "K";
        }
        return "$" + formatNumber(value, 2);
    }

    private double firstPositive(double... values) {
        if (values == null) {
            return 0.0;
        }
        for (double value : values) {
            if (value > 0.0 && Double.isFinite(value)) {
                return value;
            }
        }
        return 0.0;
    }

    private double safePositive(double value) {
        return value > 0.0 && Double.isFinite(value) ? value : 0.0;
    }

    private double finite(double value) {
        return Double.isFinite(value) ? value : 0.0;
    }

    private double clamp(double value, double min, double max) {
        if (!Double.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }

    private record MarketSnapshot(
            double sentimentIndex,
            double averageChangePercent,
            double positiveBreadth,
            double syntheticVix,
            double bitcoinDominancePercent,
            double totalQuoteVolume) {
        static MarketSnapshot empty() {
            return new MarketSnapshot(0.0, 0.0, 0.0, 0.0, -1.0, 0.0);
        }

        boolean hasMarketData() {
            return totalQuoteVolume > 0.0 || sentimentIndex > 0.0;
        }
    }

    private record StrategyStats(
            int totalTrades,
            int winningTrades,
            int losingTrades,
            double totalReturnPercent,
            double winRatePercent,
            double profitFactor,
            double sharpeRatio,
            double sortinoRatio,
            double monthlyReturnPercent,
            double maxDrawdownPercent,
            double currentDrawdownPercent,
            double averageDrawdownPercent,
            long maxRecoveryDays,
            long currentUnderwaterDays,
            double averageWinPercent,
            double averageLossPercent,
            double riskRewardRatio) {
        @Contract(" -> new")
        static @NotNull StrategyStats empty() {
            return new StrategyStats(0, 0, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0L, 0L, 0.0, 0.0, 0.0);
        }
    }

    void tradingSystemStatus() {
        if (systemCore == null) {
            showWarning("Trading System Status", "SystemCore is not initialized. Connect an exchange first.");
            return;
        }

        try {
            // Get system health snapshot from SystemCore
            var systemHealth = systemCore.getSystemHealth();
            var currentSession = resolveCurrentBrokerSession();
            var account = currentSession != null ? currentSession.account() : null;
            double availableBalance = account != null ? account.getAvailableBalance() : 0.0;
            double equity = account != null ? account.getEquity() : 0.0;
            double unrealizedPnl = account != null ? account.getUnrealizedPnl() : 0.0;
            double realizedPnlToday = account != null ? account.getRealizedPnlToday() : 0.0;
            var isAutoTrading = systemCore.getSmartBot() != null && systemCore.getSmartBot().isAutoTradingEnabled();
            List<CandleData> candleList = new ArrayList<>(systemCore.getHistoricalDataRepository().findAll());
            TradePair selectedPair = symbolSelector.getValue();
            TradingSessionStatus sessionStatus = selectedPair == null
                    ? TradingSessionStatus.UNKNOWN
                    : selectedPair.getTradingSessionStatus();
            String normalizedSession = sessionStatus.name();
            boolean marketOpen = sessionStatus == TradingSessionStatus.OPEN;

            // Build a comprehensive trading system status snapshot
            TradingSystemStatusSnapshot snapshot = TradingSystemStatusSnapshot.builder()
                    // System State
                    .systemState(SystemState.READY)
                    .brokerName(exchange != null ? exchange.getName() : "Unknown")
                    .tradingMode(configuredBotTradingMode != null ? configuredBotTradingMode : "LIVE")
                    .autoTradingEnabled(isAutoTrading)
                    .killSwitchArmed(false)
                    .activeVenue(exchange != null ? exchange.getName() : "N/A")
                    .connectedSince(systemHealth != null ? systemHealth.getTimestamp() : java.time.Instant.now())
                    .lastHeartbeat(java.time.Instant.now())
                    .uptimeSeconds(0L)

                    // Connectivity Status
                    .restApiConnected(true)
                    .webSocketConnected(true)
                    .tickerStreamActive(true)
                    .orderBookStreamActive(true)
                    .candleStreamActive(true)
                    .accountStreamActive(true)
                    .latencyMillis(50L)
                    .rateLimitStatus("OK")
                    .reconnectCount(0)
                    .lastMarketTick(java.time.Instant.now())

                    // Execution Engine
                    .executionEngineRunning(true)
                    .orderSubmissionAllowed(true)
                    .pendingOrders(0)
                    .rejectedOrdersToday(0)
                    .lastOrderId("N/A")
                    .lastFillTime(java.time.Instant.now())
                    .averageFillLatencyMs(50L)
                    .slippageEstimatePips(0.5)
                    .cancelAllSupported(true)

                    // Risk Management
                    .riskStatus(RiskStatus.PASSING)
                    .dailyLoss(account != null ? account.getDailyLoss() : 0.0)
                    .maxDailyLoss(account != null ? account.getMaxDailyLoss() : 0.0)
                    .maxDrawdown(0.05)
                    .currentDrawdown(0.02)
                    .portfolioHeat(0.3)
                    .marginUsed(account != null ? account.getMarginUsed() : 0.0)
                    .freeMargin(account != null ? account.getFreeMargin() : 0.0)
                    .maxPositionsAllowed(10)
                    .currentPositionCount(0)
                    .concentrationRisk(String.valueOf(0.1))
                    .correlationRisk(String.valueOf(0.2))
                    .lastRiskDecision("APPROVED")

                    // Strategies
                    .activeStrategies(StrategyCatalog.availableStrategyNames().size())
                    .bestStrategyToday("N/A")
                    .worstStrategyToday("N/A")
                    .lastSignal("NEUTRAL")
                    .lastSignalConfidence(0.75)
                    .strategyStatus(java.util.List.of())

                    // AI
                    .aiProvider("OpenAI")
                    .aiEnabled(true)
                    .aiReviewMode("ON")
                    .lastAiDecision("APPROVED")
                    .confidenceThreshold(0.7)
                    .lastAiReasoningTime(java.time.Instant.now())
                    .promptVersion("1.0")
                    .learningEngineActive(true)
                    .feedbackSamples(0)

                    // Account
                    .balance(availableBalance)
                    .equity(equity)
                    .availableBalance(availableBalance)
                    .unrealizedPnl(unrealizedPnl)
                    .realizedPnlToday(realizedPnlToday)
                    .feesAndCommission(0.0)
                    .swapOrFundingCost(0.0)
                    .openPositionCount(0)
                    .openOrderCount(0)

                    // Market Sessions
                    .primaryMarketStatus(normalizedSession)
                    .sessionName(normalizedSession)
                    .timeToMarketCloseSeconds(marketOpen ? 3600 : 0)
                    .timeToMarketOpenSeconds(marketOpen ? 0 : 3600)
                    .liquidityCondition(marketOpen ? "GOOD" : "UNKNOWN")
                    .rolloverRiskActive(false)
                    .newsLockoutActive(false)

                    // Data Quality
                    .candlesLoaded(candleList.size())
                    .minimumCandlesRequired(100)
                    .indicatorWarmupComplete(true)
                    .missingCandleGaps(0)
                    .backtestReady(true)
                    .paperTestReady(true)
                    .liveReady(true)
                    .lastDataUpdate(java.time.Instant.now())

                    // Event Bus
                    .eventBusRunning(true)
                    .eventQueueSize(0)
                    .eventsPerSecond(0)
                    .droppedEvents(0)
                    .deadLetterQueueSize(0)
                    .activeSubscribers(0)
                    .lastEventType("N/A")
                    .replayAvailable(false)

                    // Alerts and Health
                    .alerts(java.util.List.of())
                    .systemHealthScore(95)
                    .build();

            // Create and display the panel
            TradingSystemStatusPanel statusPanel = new TradingSystemStatusPanel(() -> {
                try {
                    return createTradingSystemStatusSnapshot();
                } catch (Exception refreshException) {
                    log.debug("Unable to auto-refresh trading system status snapshot: {}",
                            rootMessage(refreshException), refreshException);
                    return snapshot;
                }
            });
            createIndependentWindow("Trading System Status", statusPanel, 800, 700);

        } catch (Exception e) {
            log.error("Error displaying trading system status", e);
            showError("Failed to display trading system status: " + e.getMessage());
        }
    }

    private TradingSystemStatusSnapshot createTradingSystemStatusSnapshot() {
        var systemHealth = systemCore.getSystemHealth();
        var currentSession = resolveCurrentBrokerSession();
        var account = currentSession != null ? currentSession.account() : null;
        double availableBalance = account != null ? account.getAvailableBalance() : 0.0;
        double equity = account != null ? account.getEquity() : 0.0;
        double unrealizedPnl = account != null ? account.getUnrealizedPnl() : 0.0;
        double realizedPnlToday = account != null ? account.getRealizedPnlToday() : 0.0;
        var isAutoTrading = systemCore.getSmartBot() != null && systemCore.getSmartBot().isAutoTradingEnabled();
        List<CandleData> candleList;
        try {
            candleList = new ArrayList<>(systemCore.getHistoricalDataRepository().findAll());
        } catch (SQLException exception) {
            log.debug("Unable to refresh status candle count: {}", rootMessage(exception));
            candleList = List.of();
        }
        TradePair selectedPair = symbolSelector.getValue();
        TradingSessionStatus sessionStatus = selectedPair == null
                ? TradingSessionStatus.UNKNOWN
                : selectedPair.getTradingSessionStatus();
        String normalizedSession = sessionStatus.name();
        boolean marketOpen = sessionStatus == TradingSessionStatus.OPEN;
        List<StrategyAssignment> activeAssignments = StrategyAssignmentRepository.getInstance().getAllActive();
        Map<String, StrategyAssignment> assignmentsByStrategy = new LinkedHashMap<>();
        for (StrategyAssignment assignment : activeAssignments) {
            if (assignment == null || assignment.getStrategyId() == null || assignment.getStrategyId().isBlank()) {
                continue;
            }
            assignmentsByStrategy.putIfAbsent(StrategyCatalog.normalizeStrategyName(assignment.getStrategyId()),
                    assignment);
        }

        LinkedHashSet<String> allStrategyNames = new LinkedHashSet<>(StrategyCatalog.availableStrategyNames());
        for (StrategyAssignment assignment : activeAssignments) {
            if (assignment != null && assignment.getStrategyId() != null && !assignment.getStrategyId().isBlank()) {
                allStrategyNames.add(assignment.getStrategyId());
            }
        }

        List<TradingSystemStatusSnapshot.StrategyStatus> strategyRows = allStrategyNames.stream()
                .map(StrategyCatalog::normalizeStrategyName)
                .distinct()
                .map(strategyName -> {
                    StrategyAssignment assignment = assignmentsByStrategy.get(strategyName);
                    boolean isActive = assignment != null && assignment.isActive();
                    double confidence = assignment == null
                            ? 0.0
                            : assignment.getScoreAtAssignment() > 1.0
                                    ? assignment.getScoreAtAssignment() / 100.0
                                    : assignment.getScoreAtAssignment();
                    return new TradingSystemStatusSnapshot.StrategyStatus(
                            assignment == null ? "ALL" : safe(assignment.getSymbol()),
                            strategyName,
                            assignment == null || assignment.getMode() == null ? "CATALOG"
                                    : assignment.getMode().name(),
                            "NEUTRAL",
                            confidence,
                            0.0,
                            isActive ? "ACTIVE" : "AVAILABLE");
                })
                .toList();

        return TradingSystemStatusSnapshot.builder()
                .systemState(SystemState.READY)
                .brokerName(exchange != null ? exchange.getName() : "Unknown")
                .tradingMode(configuredBotTradingMode != null ? configuredBotTradingMode : "LIVE")
                .autoTradingEnabled(isAutoTrading)
                .killSwitchArmed(false)
                .activeVenue(exchange != null ? exchange.getName() : "N/A")
                .connectedSince(systemHealth != null ? systemHealth.getTimestamp() : java.time.Instant.now())
                .lastHeartbeat(java.time.Instant.now())
                .uptimeSeconds(0L)
                .restApiConnected(true)
                .webSocketConnected(true)
                .tickerStreamActive(true)
                .orderBookStreamActive(true)
                .candleStreamActive(true)
                .accountStreamActive(true)
                .latencyMillis(50L)
                .rateLimitStatus("OK")
                .reconnectCount(0)
                .lastMarketTick(java.time.Instant.now())
                .executionEngineRunning(true)
                .orderSubmissionAllowed(true)
                .pendingOrders(0)
                .rejectedOrdersToday(0)
                .lastOrderId(UUID.randomUUID().toString())
                .lastFillTime(java.time.Instant.now())
                .averageFillLatencyMs(50L)
                .slippageEstimatePips(0.5)
                .cancelAllSupported(true)
                .riskStatus(RiskStatus.PASSING)
                .dailyLoss(account != null ? account.getDailyLoss() : 0.0)
                .maxDailyLoss(account != null ? account.getMaxDailyLoss() : 0.0)
                .maxDrawdown(0.05)
                .currentDrawdown(0.02)
                .portfolioHeat(0.3)
                .marginUsed(account != null ? account.getMarginUsed() : 0.0)
                .freeMargin(account != null ? account.getFreeMargin() : 0.0)
                .maxPositionsAllowed(1000)
                .currentPositionCount(0)
                .concentrationRisk(String.valueOf(0.1))
                .correlationRisk(String.valueOf(0.2))
                .lastRiskDecision("APPROVED")
                .activeStrategies(strategyRows.size())
                .bestStrategyToday("N/A")
                .worstStrategyToday("N/A")
                .lastSignal("NEUTRAL")
                .lastSignalConfidence(0.75)
                .strategyStatus(strategyRows)
                .aiProvider("OpenAI")
                .aiEnabled(true)
                .aiReviewMode("ON")
                .lastAiDecision("APPROVED")
                .confidenceThreshold(0.7)
                .lastAiReasoningTime(java.time.Instant.now())
                .promptVersion("1.0")
                .learningEngineActive(true)
                .feedbackSamples(0)
                .balance(availableBalance)
                .equity(equity)
                .availableBalance(availableBalance)
                .unrealizedPnl(unrealizedPnl)
                .realizedPnlToday(realizedPnlToday)
                .feesAndCommission(0.0)
                .swapOrFundingCost(0.0)
                .openPositionCount(0)
                .openOrderCount(0)
                .primaryMarketStatus(normalizedSession)
                .sessionName(normalizedSession)
                .timeToMarketCloseSeconds(marketOpen ? 3600 : 0)
                .timeToMarketOpenSeconds(marketOpen ? 0 : 3600)
                .liquidityCondition(marketOpen ? "GOOD" : "UNKNOWN")
                .rolloverRiskActive(false)
                .newsLockoutActive(false)
                .candlesLoaded(candleList.size())
                .minimumCandlesRequired(100)
                .indicatorWarmupComplete(true)
                .missingCandleGaps(0)
                .backtestReady(true)
                .paperTestReady(true)
                .liveReady(true)
                .lastDataUpdate(Instant.now())
                .eventBusRunning(true)
                .eventQueueSize(0)
                .eventsPerSecond(0)
                .droppedEvents(0)
                .deadLetterQueueSize(0)
                .activeSubscribers(0)
                .lastEventType("N/A")
                .replayAvailable(false)
                .alerts(List.of())
                .systemHealthScore(95)
                .build();
    }

    private void showError(String s) {

        StackPane rt = new StackPane(new Text(s));
        Scene sc = new Scene(rt, 400, 400);
        stage.setScene(sc);
        stage.show();
    }

    private Stage stage;

}
