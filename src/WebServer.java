import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class WebServer {
    private static Path rootDir;
    private static Path serverDir;
    private static Path modsDir;
    private static Path pluginsDir;
    private static Path runtimeDir;
    private static Path playitDir;
    private static Path webDir;
    private static Path backupsDir;
    private static Path configFile;

    private static int boundPort = 8888;
    private static final String SESSION_TOKEN = generateSecureToken();

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(20))
            .build();

    private static final String USER_AGENT = "MC-Server-Manager-VN/2.0 (https://github.com/HoangHaoHanx/Install_minecraft_server)";
    private static final long MAX_UPLOAD_BYTES = 256L * 1024L * 1024L; // 256 MB
    private static final long MAX_EDIT_TEXT_BYTES = 512L * 1024L;      // 512 KB

    private static volatile Process mcProcess = null;
    private static volatile BufferedWriter mcStdin = null;
    private static volatile Process playitProcess = null;

    private static final Deque<String> serverLogs = new ArrayDeque<>();
    private static final Deque<String> playitLogs = new ArrayDeque<>();
    private static volatile String playitClaimUrl = "";
    private static volatile String taskStatus = "idle";
    private static volatile String taskMessage = "";
    private static volatile long taskSeq = 0L;

    private static final AtomicBoolean TASK_RUNNING = new AtomicBoolean(false);
    private static final Object LOCK = new Object();

    private static String generateSecureToken() {
        byte[] buf = new byte[32];
        new SecureRandom().nextBytes(buf);
        StringBuilder sb = new StringBuilder(64);
        for (byte b : buf) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static void main(String[] args) throws Exception {
        Path cwd = Paths.get("").toAbsolutePath().normalize();
        if (Files.exists(cwd.resolve("server_config.json"))
                || Files.exists(cwd.resolve("web_panel"))
                || Files.exists(cwd.resolve("install_linux_mac.sh"))
                || Files.exists(cwd.resolve("manager.ps1"))) {
            rootDir = cwd;
        } else if (cwd.getParent() != null && Files.exists(cwd.getParent().resolve("server_config.json"))) {
            rootDir = cwd.getParent();
        } else {
            rootDir = cwd;
        }

        serverDir = rootDir.resolve("server");
        modsDir = serverDir.resolve("mods");
        pluginsDir = serverDir.resolve("plugins");
        runtimeDir = rootDir.resolve("runtime");
        playitDir = rootDir.resolve("playit");
        webDir = rootDir.resolve("web_panel");
        backupsDir = rootDir.resolve("backups");
        configFile = rootDir.resolve("server_config.json");

        for (int i = 0; i < args.length; i++) {
            if ("--check".equals(args[i])) {
                ensureDirectories();
                System.out.println("WebServer check OK. Root=" + rootDir + ", Arch=" + getArch() + ", OS=" + getOsType());
                return;
            }
            if ("--cli".equals(args[i]) && i + 1 < args.length) {
                ensureDirectories();
                runCliAction(Arrays.copyOfRange(args, i + 1, args.length));
                return;
            }
        }

        ensureDirectories();
        Map<String, Object> cfg = loadConfig();
        boundPort = clampInt(getInt(cfg, "web_port", 8888), 1024, 65535);
        for (int i = 0; i < args.length; i++) {
            if ("--port".equals(args[i]) && i + 1 < args.length) {
                boundPort = clampInt(parseSafeInt(args[i + 1], boundPort), 1024, 65535);
            }
        }

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", boundPort), 0);
        server.setExecutor(Executors.newCachedThreadPool());

        registerRoute(server, "/", false, false, WebServer::handleStatic);
        registerRoute(server, "/api/status", true, false, WebServer::handleStatus);
        registerRoute(server, "/api/server/start", true, true, WebServer::handleServerStart);
        registerRoute(server, "/api/server/stop", true, true, WebServer::handleServerStop);
        registerRoute(server, "/api/server/restart", true, true, WebServer::handleServerRestart);
        registerRoute(server, "/api/server/command", true, true, WebServer::handleServerCommand);
        registerRoute(server, "/api/playit/start", true, true, WebServer::handlePlayitStart);
        registerRoute(server, "/api/playit/stop", true, true, WebServer::handlePlayitStop);
        registerRoute(server, "/api/config/save", true, true, WebServer::handleConfigSave);
        registerRoute(server, "/api/install/loader", true, true, WebServer::handleInstallLoader);
        registerRoute(server, "/api/install/auto", true, true, WebServer::handleInstallAuto);
        registerRoute(server, "/api/modrinth/search", true, false, WebServer::handleModrinthSearch);
        registerRoute(server, "/api/mods/install", true, true, WebServer::handleModsInstall);
        registerRoute(server, "/api/mods/list", true, false, WebServer::handleModsList);
        registerRoute(server, "/api/mods/upload", true, true, WebServer::handleModsUpload);
        registerRoute(server, "/api/mods/toggle", true, true, WebServer::handleModsToggle);
        registerRoute(server, "/api/mods/delete", true, true, WebServer::handleModsDelete);
        registerRoute(server, "/api/properties", true, false, WebServer::handleProperties);
        registerRoute(server, "/api/files/list", true, false, WebServer::handleFilesList);
        registerRoute(server, "/api/files/read", true, false, WebServer::handleFilesRead);
        registerRoute(server, "/api/files/write", true, true, WebServer::handleFilesWrite);
        registerRoute(server, "/api/backups/list", true, false, WebServer::handleBackupsList);
        registerRoute(server, "/api/backups/create", true, true, WebServer::handleBackupsCreate);

        server.start();
        System.out.println("============================================================");
        System.out.println("  WEB GUI QUAN LY SERVER MINECRAFT (BAO MAT CSRF TOKEN):");
        System.out.println("  http://127.0.0.1:" + boundPort);
        System.out.println("  Nhan Ctrl+C de tat Web GUI (hoac dong cua so nay).");
        System.out.println("============================================================");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            stopMcServerSync();
            stopPlayitSync();
        }));
    }

    @FunctionalInterface
    interface ExchangeHandler {
        void handle(HttpExchange ex) throws Exception;
    }

    private static void registerRoute(HttpServer server, String path, boolean requireToken, boolean requirePost, ExchangeHandler handler) {
        server.createContext(path, ex -> {
            try {
                ex.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
                ex.getResponseHeaders().set("X-Frame-Options", "DENY");
                ex.getResponseHeaders().set("Cache-Control", "no-store");

                if (!validateHostAndOrigin(ex)) {
                    sendJson(ex, 403, mapOf("ok", false, "message", "Tu choi truy cap: Host/Origin khong hop le (Chong DNS Rebinding/CSRF)."));
                    return;
                }
                if (requirePost && !"POST".equalsIgnoreCase(ex.getRequestMethod())) {
                    sendJson(ex, 405, mapOf("ok", false, "message", "Phuong thuc HTTP khong duoc phep (Yeu cau POST)."));
                    return;
                }
                if (requireToken) {
                    String token = ex.getRequestHeaders().getFirst("X-MC-Token");
                    if (!SESSION_TOKEN.equals(token)) {
                        sendJson(ex, 401, mapOf("ok", false, "message", "Phien lam viec het han hoac thieu X-MC-Token. Hay tai lai trang (F5)!"));
                        return;
                    }
                }
                handler.handle(ex);
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : e.toString();
                try {
                    sendJson(ex, 400, mapOf("ok", false, "message", "Loi xu ly yeu cau: " + msg));
                } catch (IOException ignored) {
                }
            } finally {
                ex.close();
            }
        });
    }

    private static boolean validateHostAndOrigin(HttpExchange ex) {
        String host = ex.getRequestHeaders().getFirst("Host");
        if (host != null && !host.isEmpty()) {
            String h = host.toLowerCase(Locale.ROOT).trim();
            boolean validHost = h.equals("127.0.0.1:" + boundPort)
                    || h.equals("localhost:" + boundPort)
                    || h.equals("127.0.0.1")
                    || h.equals("localhost");
            if (!validHost) return false;
        }
        String origin = ex.getRequestHeaders().getFirst("Origin");
        if (origin != null && !origin.isEmpty()) {
            String o = origin.toLowerCase(Locale.ROOT).trim();
            return o.equals("http://127.0.0.1:" + boundPort) || o.equals("http://localhost:" + boundPort);
        }
        return true;
    }

    private static void runCliAction(String[] cli) throws Exception {
        String action = cli[0];
        Map<String, Object> cfg = loadConfig();
        String ver = getStr(cfg, "mc_version", "1.21.11");
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);

        switch (action) {
            case "full-auto":
                ensureServerJava(ver);
                installServerLoader(ver, loader, cfg);
                installPlayit();
                saveConfig(cfg);
                generateStartupScripts(cfg);
                break;
            case "install-mc":
                if (cli.length >= 2 && !cli[1].isEmpty()) ver = cli[1].trim();
                if (cli.length >= 3 && !cli[2].isEmpty()) loader = cli[2].trim().toLowerCase(Locale.ROOT);
                cfg.put("mc_version", ver);
                cfg.put("loader", loader);
                ensureServerJava(ver);
                installServerLoader(ver, loader, cfg);
                saveConfig(cfg);
                generateStartupScripts(cfg);
                break;
            case "install-playit":
                installPlayit();
                break;
            case "install-mod":
                if (cli.length < 2) throw new IllegalArgumentException("Thieu slug mod/plugin");
                Path dirMod = isPluginLoader(loader) ? pluginsDir : modsDir;
                Files.createDirectories(dirMod);
                installFromModrinth(cli[1].trim(), ver, loader, dirMod);
                break;
            case "install-url":
                if (cli.length < 2) throw new IllegalArgumentException("Thieu URL");
                Path dirUrl = isPluginLoader(loader) ? pluginsDir : modsDir;
                Files.createDirectories(dirUrl);
                String u = cli[1].trim();
                if (!u.startsWith("http://") && !u.startsWith("https://")) {
                    throw new IllegalArgumentException("Chi ho tro URL http/https");
                }
                String fn = u.substring(u.lastIndexOf('/') + 1).split("\\?")[0];
                if (!fn.toLowerCase(Locale.ROOT).endsWith(".jar")) fn = "custom_" + System.currentTimeMillis() + ".jar";
                downloadFile(u, dirUrl.resolve(sanitizeFilename(fn)));
                break;
            case "install-pack":
                String pack = cli.length >= 2 ? cli[1] : "mod_opt";
                String[] slugs = "plugin_base".equals(pack)
                        ? new String[]{"spark", "chunky", "viaversion", "viabackwards", "luckperms"}
                        : new String[]{"fabric-api", "lithium", "ferrite-core", "spark", "chunky"};
                Path dirPack = isPluginLoader(loader) ? pluginsDir : modsDir;
                Files.createDirectories(dirPack);
                int okCount = 0;
                List<String> skipped = new ArrayList<>();
                for (String s : slugs) {
                    try {
                        installFromModrinth(s, ver, loader, dirPack);
                        okCount++;
                    } catch (Exception e) {
                        skipped.add(s);
                    }
                }
                if (okCount == 0) {
                    throw new IllegalStateException("Khong co goi nao tuong thich voi MC " + ver + " (" + loader + ").");
                }
                if (!skipped.isEmpty()) {
                    System.out.println("Bo qua cac goi chua co ban cho " + ver + " (" + loader + "): " + String.join(", ", skipped));
                }
                break;
            case "regen-scripts":
                generateStartupScripts(cfg);
                break;
            default:
                throw new IllegalArgumentException("CLI action khong hop le: " + action);
        }
    }

    private static void ensureDirectories() throws IOException {
        Files.createDirectories(serverDir);
        Files.createDirectories(modsDir);
        Files.createDirectories(pluginsDir);
        Files.createDirectories(runtimeDir);
        Files.createDirectories(playitDir);
        Files.createDirectories(webDir);
        Files.createDirectories(backupsDir);
        if (!Files.exists(configFile)) {
            Map<String, Object> def = defaultConfigMap();
            saveConfig(def);
        }
    }

    private static Map<String, Object> defaultConfigMap() {
        Map<String, Object> def = new LinkedHashMap<>();
        def.put("mc_version", "1.21.11");
        def.put("loader", "fabric");
        def.put("ram_min_mb", 4096);
        def.put("ram_max_mb", 6144);
        def.put("flag_profile", "meowice_g1gc");
        def.put("server_jar", "server.jar");
        def.put("web_port", 8888);
        def.put("auto_playit", true);
        return def;
    }

    private static void handleStatic(HttpExchange ex) throws IOException {
        if (!"GET".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, mapOf("ok", false, "message", "Method not allowed"));
            return;
        }
        String reqPath = ex.getRequestURI().getPath();
        if (!"/".equals(reqPath) && !"/index.html".equals(reqPath)) {
            sendText(ex, 404, "404 Not Found");
            return;
        }
        Path index = webDir.resolve("index.html");
        if (!Files.exists(index)) {
            Path srcIndex = rootDir.resolve("src").resolve("index.html");
            if (Files.exists(srcIndex)) index = srcIndex;
        }
        if (!Files.exists(index)) {
            sendText(ex, 404, "Khong tim thay web_panel/index.html");
            return;
        }
        String html = Files.readString(index, StandardCharsets.UTF_8);
        String metaTag = "<meta name=\"mc-session-token\" content=\"" + SESSION_TOKEN + "\" />";
        if (html.contains("__MC_SESSION_TOKEN__")) {
            html = html.replace("__MC_SESSION_TOKEN__", SESSION_TOKEN);
        } else if (html.contains("</head>")) {
            html = html.replace("</head>", "  " + metaTag + "\n</head>");
        } else {
            html = metaTag + "\n" + html;
        }
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void handleStatus(HttpExchange ex) throws IOException {
        Map<String, Object> cfg = loadConfig();
        String ver = getStr(cfg, "mc_version", "1.21.11");
        int reqJava = getRequiredJavaMajor(ver);
        String javaPath = findJavaForServer(ver);
        boolean srvInstalled = isServerInstalled(cfg);
        boolean playitInstalled = findPlayitBinary() != null;

        long totalMemMb = Runtime.getRuntime().maxMemory() / (1024 * 1024);
        long freeDiskGb = -1L;
        try {
            FileStore fs = Files.getFileStore(rootDir);
            freeDiskGb = fs.getUsableSpace() / (1024L * 1024L * 1024L);
        } catch (Exception ignored) {
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("ok", true);
        res.put("config", cfg);
        res.put("os", getOsDisplay());
        res.put("arch", getArch());
        res.put("required_java", reqJava);
        res.put("java_path", javaPath != null ? javaPath : "");
        res.put("java_installed", javaPath != null);
        res.put("server_installed", srvInstalled);
        res.put("playit_installed", playitInstalled);
        res.put("server_running", mcProcess != null && mcProcess.isAlive());
        res.put("playit_running", playitProcess != null && playitProcess.isAlive());
        res.put("playit_claim_url", playitClaimUrl);
        res.put("flags_preview", buildFlagsPreview(cfg));
        res.put("task_status", taskStatus);
        res.put("task_message", taskMessage);
        res.put("task_seq", taskSeq);
        res.put("free_disk_gb", freeDiskGb);
        res.put("panel_heap_mb", totalMemMb);
        res.put("docker_crafty_ready", Files.exists(rootDir.resolve("docker/crafty/docker-compose.yml")));
        res.put("docker_mcsm_ready", Files.exists(rootDir.resolve("docker/mcsmanager/docker-compose.yml")));
        synchronized (serverLogs) {
            res.put("server_logs", new ArrayList<>(serverLogs));
        }
        synchronized (playitLogs) {
            res.put("playit_logs", new ArrayList<>(playitLogs));
        }
        sendJson(ex, 200, res);
    }

    private static void handleServerStart(HttpExchange ex) throws IOException {
        try {
            String msg = startMcServer();
            sendJson(ex, 200, mapOf("ok", true, "message", msg));
        } catch (Exception e) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Loi khoi dong server: " + e.getMessage()));
        }
    }

    private static void handleServerStop(HttpExchange ex) throws IOException {
        stopMcServerSync();
        sendJson(ex, 200, mapOf("ok", true, "message", "Da dung server Minecraft an toan."));
    }

    private static void handleServerRestart(HttpExchange ex) throws IOException {
        boolean started = runAsyncTask("Dang khoi dong lai server Minecraft...", () -> {
            stopMcServerSync();
            Thread.sleep(1000);
            startMcServer();
            return "Da khoi dong lai server Minecraft.";
        });
        if (!started) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Dang co tien trinh xu ly khac chay, vui long doi!"));
            return;
        }
        sendJson(ex, 200, mapOf("ok", true, "message", "Dang khoi dong lai server..."));
    }

    private static void handleServerCommand(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        String cmd = getStr(body, "command", "").trim();
        if (cmd.isEmpty()) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Lenh trong."));
            return;
        }
        if (cmd.contains("\n") || cmd.contains("\r")) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Lenh chua ky tu xuong dong khong hop le."));
            return;
        }
        if (mcProcess == null || !mcProcess.isAlive() || mcStdin == null) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Server chua chay."));
            return;
        }
        synchronized (LOCK) {
            mcStdin.write(cmd);
            mcStdin.newLine();
            mcStdin.flush();
        }
        appendLog(serverLogs, "> " + cmd);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da gui lenh: " + cmd));
    }

    private static void handlePlayitStart(HttpExchange ex) throws IOException {
        boolean started = runAsyncTask("Dang khoi dong Playit.gg...", () -> {
            if (findPlayitBinary() == null) {
                installPlayit();
            }
            return startPlayit();
        });
        if (!started) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Dang co tien trinh khac chay, vui long doi!"));
            return;
        }
        sendJson(ex, 200, mapOf("ok", true, "message", "Dang khoi dong Playit.gg..."));
    }

    private static void handlePlayitStop(HttpExchange ex) throws IOException {
        stopPlayitSync();
        sendJson(ex, 200, mapOf("ok", true, "message", "Da tat Playit.gg."));
    }

    private static void handleConfigSave(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        Map<String, Object> cfg = loadConfig();
        if (body.containsKey("mc_version")) {
            String v = getStr(body, "mc_version", "1.21.11").trim();
            if (!v.isEmpty()) cfg.put("mc_version", v);
        }
        if (body.containsKey("loader")) {
            cfg.put("loader", getStr(body, "loader", "fabric").toLowerCase(Locale.ROOT).trim());
        }
        int rMin = clampInt(getInt(body, "ram_min_mb", getInt(cfg, "ram_min_mb", 4096)), 512, 131072);
        int rMax = clampInt(getInt(body, "ram_max_mb", getInt(cfg, "ram_max_mb", 6144)), 512, 131072);
        if (rMin > rMax) rMin = rMax;
        cfg.put("ram_min_mb", rMin);
        cfg.put("ram_max_mb", rMax);

        if (body.containsKey("flag_profile")) {
            cfg.put("flag_profile", getStr(body, "flag_profile", "meowice_g1gc").trim());
        }
        if (body.containsKey("auto_playit")) {
            cfg.put("auto_playit", Boolean.TRUE.equals(body.get("auto_playit")));
        }
        saveConfig(cfg);
        generateStartupScripts(cfg);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da luu cau hinh RAM (" + rMin + "-" + rMax + "MB) & cap nhat JVM Flags!"));
    }

    private static void handleInstallLoader(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        String ver = getStr(body, "mc_version", "1.21.11").trim();
        String loader = getStr(body, "loader", "fabric").trim().toLowerCase(Locale.ROOT);
        if (!ver.matches("[0-9A-Za-z._-]+")) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Phien ban Minecraft khong hop le."));
            return;
        }
        boolean started = runAsyncTask("Dang tai va cai dat MC " + ver + " (" + loader + ")...", () -> {
            stopMcServerSync();
            ensureServerJava(ver);
            Map<String, Object> cfg = loadConfig();
            cfg.put("mc_version", ver);
            cfg.put("loader", loader);
            installServerLoader(ver, loader, cfg);
            saveConfig(cfg);
            generateStartupScripts(cfg);
            return "Cai dat thanh cong Minecraft " + ver + " voi loader " + loader.toUpperCase(Locale.ROOT) + "!";
        });
        if (!started) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Dang co tien trinh cai dat khac chay, vui long doi hoan tat!"));
            return;
        }
        sendJson(ex, 200, mapOf("ok", true, "message", "Dang tai Minecraft " + ver + " (" + loader + ")..."));
    }

    private static void handleInstallAuto(HttpExchange ex) throws IOException {
        boolean started = runAsyncTask("Dang tu dong cai dat Java + MC + Playit.gg + Flags...", () -> {
            stopMcServerSync();
            Map<String, Object> cfg = loadConfig();
            String ver = getStr(cfg, "mc_version", "1.21.11");
            String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);
            ensureServerJava(ver);
            installServerLoader(ver, loader, cfg);
            installPlayit();
            saveConfig(cfg);
            generateStartupScripts(cfg);
            return "Hoan tat cai dat toan bo (Java + MC " + ver + " " + loader.toUpperCase(Locale.ROOT) + " + Playit.gg + Flags)!";
        });
        if (!started) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Dang co tien trinh cai dat khac chay, vui long doi!"));
            return;
        }
        sendJson(ex, 200, mapOf("ok", true, "message", "Dang chay cai dat tu dong toan bo..."));
    }

    private static void handleModrinthSearch(HttpExchange ex) throws IOException {
        Map<String, String> qs = parseQuery(ex.getRequestURI().getRawQuery());
        String q = qs.getOrDefault("q", "");
        String ver = qs.getOrDefault("version", "1.21.11");
        String loader = qs.getOrDefault("loader", "fabric").toLowerCase(Locale.ROOT);

        String projectType = isPluginLoader(loader) ? "plugin" : "mod";
        List<String> facets = new ArrayList<>();
        facets.add("[\"project_type:" + projectType + "\"]");
        if (!ver.isEmpty()) facets.add("[\"versions:" + ver + "\"]");
        if (!"vanilla".equals(loader)) {
            List<String> compatLoaders = getCompatibleModrinthLoaders(loader);
            List<String> catOr = new ArrayList<>();
            for (String cl : compatLoaders) {
                catOr.add("\"categories:" + cl + "\"");
            }
            facets.add("[" + String.join(",", catOr) + "]");
        }

        String url = "https://api.modrinth.com/v2/search?limit=15&query=" + urlEnc(q) +
                "&facets=" + urlEnc("[" + String.join(",", facets) + "]");
        try {
            String json = httpGet(url);
            sendRawJson(ex, 200, json);
        } catch (Exception e) {
            sendJson(ex, 200, mapOf("ok", false, "hits", Collections.emptyList(), "message", e.getMessage()));
        }
    }

    private static void handleModsInstall(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        Map<String, Object> cfg = loadConfig();
        String ver = getStr(cfg, "mc_version", "1.21.11");
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);
        String source = getStr(body, "source", "modrinth");

        try {
            Path targetDir = isPluginLoader(loader) ? pluginsDir : modsDir;
            Files.createDirectories(targetDir);

            if ("url".equals(source)) {
                String url = getStr(body, "url", "").trim();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    sendJson(ex, 200, mapOf("ok", false, "message", "URL khong hop le (chi ho tro http/https)."));
                    return;
                }
                String fileName = url.substring(url.lastIndexOf('/') + 1).split("\\?")[0];
                if (!fileName.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                    fileName = "downloaded_" + System.currentTimeMillis() + ".jar";
                }
                fileName = sanitizeFilename(fileName);
                downloadFile(url, targetDir.resolve(fileName));
                sendJson(ex, 200, mapOf("ok", true, "message", "Da tai " + fileName + " vao " + targetDir.getFileName() + "/"));
                return;
            }

            String slug = getStr(body, "slug", "").trim();
            if (slug.isEmpty()) {
                sendJson(ex, 200, mapOf("ok", false, "message", "Thieu ten/slug Modrinth."));
                return;
            }
            String installedName = installFromModrinth(slug, ver, loader, targetDir);
            sendJson(ex, 200, mapOf("ok", true, "message", "Da cai dat " + installedName + " vao " + targetDir.getFileName() + "/"));
        } catch (Exception e) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Khong the cai dat: " + e.getMessage()));
        }
    }

    private static void handleModsList(HttpExchange ex) throws IOException {
        List<Map<String, Object>> files = new ArrayList<>();
        collectJarFiles(modsDir, "mods", files);
        collectJarFiles(pluginsDir, "plugins", files);
        sendJson(ex, 200, mapOf("ok", true, "files", files));
    }

    private static void handleModsUpload(HttpExchange ex) throws IOException {
        Map<String, Object> cfg = loadConfig();
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);
        String ct = Optional.ofNullable(ex.getRequestHeaders().getFirst("Content-Type")).orElse("");

        if (ct.toLowerCase(Locale.ROOT).startsWith("application/octet-stream")) {
            String rawName = Optional.ofNullable(ex.getRequestHeaders().getFirst("X-File-Name")).orElse("");
            String filename = sanitizeFilename(urlDec(rawName));
            if (!filename.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                sendJson(ex, 200, mapOf("ok", false, "message", "Chi cho phep upload file co duoi .jar!"));
                return;
            }
            String folder = Optional.ofNullable(ex.getRequestHeaders().getFirst("X-Target-Folder")).orElse("auto");
            Path targetDir = "plugins".equals(folder) || ("auto".equals(folder) && isPluginLoader(loader))
                    ? pluginsDir : modsDir;
            Files.createDirectories(targetDir);
            Path out = targetDir.resolve(filename);
            long total = 0L;
            byte[] buf = new byte[65536];
            try (InputStream is = ex.getRequestBody();
                 OutputStream os = Files.newOutputStream(out)) {
                int r;
                while ((r = is.read(buf)) != -1) {
                    total += r;
                    if (total > MAX_UPLOAD_BYTES) {
                        throw new IOException("File vuot qua gioi han 256MB.");
                    }
                    os.write(buf, 0, r);
                }
            } catch (IOException e) {
                Files.deleteIfExists(out);
                sendJson(ex, 200, mapOf("ok", false, "message", e.getMessage()));
                return;
            }
            sendJson(ex, 200, mapOf("ok", true, "message", "Da tai len " + filename + " (" + (total / 1024) + " KB) vao " + targetDir.getFileName() + "/"));
            return;
        }

        Map<String, Object> body = readJsonBody(ex);
        String filename = sanitizeFilename(getStr(body, "filename", ""));
        String b64 = getStr(body, "base64", "");
        String folder = getStr(body, "folder", "auto");
        if (filename.isEmpty() || !filename.toLowerCase(Locale.ROOT).endsWith(".jar") || b64.isEmpty()) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Chi chap nhan file .jar hop le."));
            return;
        }
        Path targetDir = "plugins".equals(folder) || ("auto".equals(folder) && isPluginLoader(loader))
                ? pluginsDir : modsDir;
        Files.createDirectories(targetDir);
        byte[] data = Base64.getDecoder().decode(b64);
        Files.write(targetDir.resolve(filename), data);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da tai len " + filename + " vao " + targetDir.getFileName() + "/"));
    }

    private static void handleModsToggle(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        String folder = getStr(body, "folder", "mods");
        String filename = sanitizeFilename(getStr(body, "filename", ""));
        Path dir = "plugins".equals(folder) ? pluginsDir : modsDir;
        Path file = dir.resolve(filename);
        if (!Files.exists(file)) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Khong tim thay file."));
            return;
        }
        String newName = filename.endsWith(".disabled")
                ? filename.substring(0, filename.length() - ".disabled".length())
                : filename + ".disabled";
        Files.move(file, dir.resolve(newName), StandardCopyOption.REPLACE_EXISTING);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da doi trang thai " + newName));
    }

    private static void handleModsDelete(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        String folder = getStr(body, "folder", "mods");
        String filename = sanitizeFilename(getStr(body, "filename", ""));
        Path dir = "plugins".equals(folder) ? pluginsDir : modsDir;
        Path file = dir.resolve(filename);
        if (Files.deleteIfExists(file)) {
            sendJson(ex, 200, mapOf("ok", true, "message", "Da xoa " + filename));
        } else {
            sendJson(ex, 200, mapOf("ok", false, "message", "Khong tim thay file."));
        }
    }

    private static void handleProperties(HttpExchange ex) throws IOException {
        Path propFile = serverDir.resolve("server.properties");
        if ("GET".equalsIgnoreCase(ex.getRequestMethod())) {
            ensureEulaAndProperties();
            Map<String, String> props = readPropertiesFile(propFile);
            sendJson(ex, 200, props);
            return;
        }
        if (!"POST".equalsIgnoreCase(ex.getRequestMethod())) {
            sendJson(ex, 405, mapOf("ok", false, "message", "Method Not Allowed"));
            return;
        }
        ensureEulaAndProperties();
        Map<String, Object> body = readJsonBody(ex);
        updatePropertiesPreservingComments(propFile, body);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da luu server.properties! Khoi dong lai server de ap dung."));
    }

    private static boolean isEditableConfigFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".properties") || lower.endsWith(".yml") || lower.endsWith(".yaml")
                || lower.endsWith(".json") || lower.endsWith(".toml") || lower.endsWith(".txt")
                || lower.endsWith(".conf") || lower.endsWith(".cfg") || lower.endsWith(".log");
    }

    private static Path resolveSafeServerFile(String relPath) {
        if (relPath == null || relPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Duong dan file trong.");
        }
        Path base = serverDir.toAbsolutePath().normalize();
        Path target = base.resolve(relPath.replace("\\", "/")).normalize();
        if (!target.startsWith(base) || target.equals(base)) {
            throw new SecurityException("Tu choi truy cap duong dan ngoai thu muc server/!");
        }
        return target;
    }

    private static void handleFilesList(HttpExchange ex) throws IOException {
        Files.createDirectories(serverDir);
        List<Map<String, Object>> list = new ArrayList<>();
        try (var stream = Files.walk(serverDir, 2)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> isEditableConfigFile(p.getFileName().toString()))
                    .sorted()
                    .limit(100)
                    .forEach(p -> {
                        try {
                            String rel = serverDir.relativize(p).toString().replace("\\", "/");
                            list.add(mapOf(
                                    "path", rel,
                                    "size_kb", Math.max(1, Files.size(p) / 1024),
                                    "readonly", rel.toLowerCase(Locale.ROOT).endsWith(".log")
                            ));
                        } catch (IOException ignored) {
                        }
                    });
        }
        sendJson(ex, 200, mapOf("ok", true, "files", list));
    }

    private static void handleFilesRead(HttpExchange ex) throws IOException {
        Map<String, String> qs = parseQuery(ex.getRequestURI().getRawQuery());
        Path target = resolveSafeServerFile(qs.getOrDefault("path", ""));
        if (!Files.isRegularFile(target) || !isEditableConfigFile(target.getFileName().toString())) {
            sendJson(ex, 200, mapOf("ok", false, "message", "File khong ton tai hoac khong ho tro xem van ban."));
            return;
        }
        if (Files.size(target) > MAX_EDIT_TEXT_BYTES) {
            sendJson(ex, 200, mapOf("ok", false, "message", "File lon hon 512KB, vui long mo truc tiep tren may."));
            return;
        }
        String content = Files.readString(target, StandardCharsets.UTF_8);
        sendJson(ex, 200, mapOf("ok", true, "content", content));
    }

    private static void handleFilesWrite(HttpExchange ex) throws IOException {
        Map<String, Object> body = readJsonBody(ex);
        String rel = getStr(body, "path", "");
        Path target = resolveSafeServerFile(rel);
        String fn = target.getFileName().toString();
        if (!isEditableConfigFile(fn) || fn.toLowerCase(Locale.ROOT).endsWith(".log")) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Chi cho phep chinh sua file cau hinh van ban!"));
            return;
        }
        String content = getStr(body, "content", "");
        Files.createDirectories(target.getParent());
        Files.writeString(target, content, StandardCharsets.UTF_8);
        sendJson(ex, 200, mapOf("ok", true, "message", "Da luu file server/" + rel));
    }

    private static void handleBackupsList(HttpExchange ex) throws IOException {
        Files.createDirectories(backupsDir);
        List<Map<String, Object>> list = new ArrayList<>();
        try (var stream = Files.list(backupsDir)) {
            stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".zip"))
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try {
                            list.add(mapOf(
                                    "name", p.getFileName().toString(),
                                    "size_mb", String.format(Locale.US, "%.2f", Files.size(p) / (1024.0 * 1024.0))
                            ));
                        } catch (IOException ignored) {
                        }
                    });
        }
        sendJson(ex, 200, mapOf("ok", true, "backups", list));
    }

    private static void handleBackupsCreate(HttpExchange ex) throws IOException {
        boolean started = runAsyncTask("Dang nen sao luu World & Cau hinh vao thu muc backups/...", () -> {
            Files.createDirectories(backupsDir);
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path zipOut = backupsDir.resolve("mc_backup_" + ts + ".zip");
            int count = createServerBackupZip(zipOut);
            if (count == 0) {
                Files.deleteIfExists(zipOut);
                throw new IllegalStateException("Chua co du lieu server/world de sao luu.");
            }
            return "Da tao ban sao luu thanh cong: backups/" + zipOut.getFileName() + " (" + count + " files)";
        });
        if (!started) {
            sendJson(ex, 200, mapOf("ok", false, "message", "Dang co tien trinh khac chay, vui long doi!"));
            return;
        }
        sendJson(ex, 200, mapOf("ok", true, "message", "Dang tao ban sao luu..."));
    }

    private static int createServerBackupZip(Path zipOut) throws IOException {
        if (!Files.exists(serverDir)) return 0;
        int[] count = new int[]{0};
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipOut))) {
            try (var stream = Files.walk(serverDir)) {
                stream.filter(Files::isRegularFile).forEach(p -> {
                    String rel = serverDir.relativize(p).toString().replace("\\", "/");
                    if (rel.startsWith("libraries/") || rel.startsWith("versions/") || rel.startsWith("cache/")
                            || rel.endsWith(".jar")) {
                        return;
                    }
                    try {
                        zos.putNextEntry(new ZipEntry(rel));
                        Files.copy(p, zos);
                        zos.closeEntry();
                        count[0]++;
                    } catch (IOException ignored) {
                    }
                });
            }
        }
        return count[0];
    }

    private static boolean runAsyncTask(String initialMsg, ThrowingTask task) {
        if (!TASK_RUNNING.compareAndSet(false, true)) {
            return false;
        }
        taskStatus = "running";
        taskMessage = initialMsg;
        taskSeq++;
        new Thread(() -> {
            try {
                String doneMsg = task.run();
                taskStatus = "done";
                taskMessage = doneMsg;
                taskSeq++;
            } catch (Exception e) {
                taskStatus = "error";
                taskMessage = e.getMessage() != null ? e.getMessage() : e.toString();
                taskSeq++;
                appendLog(serverLogs, "[LOI] " + taskMessage);
            } finally {
                TASK_RUNNING.set(false);
            }
        }, "mc-async-worker").start();
        return true;
    }

    @FunctionalInterface
    interface ThrowingTask {
        String run() throws Exception;
    }

    private static String startMcServer() throws Exception {
        synchronized (LOCK) {
            if (mcProcess != null && mcProcess.isAlive()) {
                return "Server dang chay roi.";
            }
            Map<String, Object> cfg = loadConfig();
            String ver = getStr(cfg, "mc_version", "1.21.11");
            String javaBin = findJavaForServer(ver);
            if (javaBin == null) {
                int req = getRequiredJavaMajor(ver);
                throw new IllegalStateException("Chua co Java " + req + " cho MC " + ver + "! Hay bam Cai Dat Phien Ban truoc.");
            }
            if (!isServerInstalled(cfg)) {
                throw new IllegalStateException("Chua cai dat file server! Hay tai phien ban MC & Loader truoc.");
            }

            ensureEulaAndProperties();
            generateStartupScripts(cfg);

            List<String> cmd = buildJavaCommandList(javaBin, cfg);
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(serverDir.toFile());
            pb.redirectErrorStream(true);

            synchronized (serverLogs) {
                serverLogs.clear();
            }
            appendLog(serverLogs, "[HE THONG] Khoi chay: " + String.join(" ", cmd));

            mcProcess = pb.start();
            mcStdin = new BufferedWriter(new OutputStreamWriter(mcProcess.getOutputStream(), StandardCharsets.UTF_8));

            Process proc = mcProcess;
            new Thread(() -> readStreamLines(proc.getInputStream(), serverLogs, false), "mc-log-reader").start();
            return "Da khoi dong server Minecraft (" + ver + ")!";
        }
    }

    private static void stopMcServerSync() {
        Process p = mcProcess;
        if (p == null || !p.isAlive()) return;
        try {
            synchronized (LOCK) {
                if (mcStdin != null) {
                    mcStdin.write("stop");
                    mcStdin.newLine();
                    mcStdin.flush();
                }
            }
            for (int i = 0; i < 40; i++) {
                if (!p.isAlive()) break;
                Thread.sleep(500);
            }
        } catch (Exception ignored) {
        }
        if (p.isAlive()) {
            p.destroyForcibly();
        }
        appendLog(serverLogs, "[HE THONG] Server da dung.");
    }

    private static String startPlayit() throws Exception {
        synchronized (LOCK) {
            if (playitProcess != null && playitProcess.isAlive()) {
                return "Playit.gg dang chay.";
            }
            Path bin = findPlayitBinary();
            if (bin == null) {
                throw new IllegalStateException("Chua tim thay file Playit.gg.");
            }
            synchronized (playitLogs) {
                playitLogs.clear();
            }
            playitClaimUrl = "";
            List<String> cmd = new ArrayList<>();
            cmd.add(bin.toAbsolutePath().toString());
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.directory(playitDir.toFile());
            pb.redirectErrorStream(true);
            playitProcess = pb.start();
            appendLog(playitLogs, "[PLAYIT] Dang khoi chay: " + bin.getFileName());
            Process p = playitProcess;
            new Thread(() -> readStreamLines(p.getInputStream(), playitLogs, true), "playit-log-reader").start();
            return "Da bat Playit.gg!";
        }
    }

    private static void stopPlayitSync() {
        Process p = playitProcess;
        if (p != null && p.isAlive()) {
            p.destroy();
            try {
                Thread.sleep(500);
            } catch (InterruptedException ignored) {
            }
            if (p.isAlive()) p.destroyForcibly();
            appendLog(playitLogs, "[PLAYIT] Da tat Playit.gg.");
        }
    }

    private static void readStreamLines(InputStream is, Deque<String> target, boolean scanPlayitClaim) {
        Pattern claimPat = Pattern.compile("https://playit\\.gg/claim/[A-Za-z0-9_-]+");
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String clean = line.replaceAll("\u001B\\[[;\\d]*[ -/]*[@-~]", "");
                appendLog(target, clean);
                if (scanPlayitClaim) {
                    Matcher m = claimPat.matcher(clean);
                    if (m.find()) {
                        playitClaimUrl = m.group(0);
                    }
                }
            }
        } catch (IOException ignored) {
        }
    }

    private static void appendLog(Deque<String> q, String line) {
        synchronized (q) {
            q.addLast(line);
            while (q.size() > 350) {
                q.removeFirst();
            }
        }
    }

    // ==================== MULTI-JDK MANAGEMENT (JDK 8 / 17 / 21-25) ====================

    public static int getRequiredJavaMajor(String mcVersion) {
        if (mcVersion == null || mcVersion.isEmpty()) return 25;
        String v = mcVersion.trim();
        String[] parts = v.split("[.-]");
        int p0 = parts.length > 0 ? parseSafeInt(parts[0], 26) : 26;
        int p1 = parts.length > 1 ? parseSafeInt(parts[1], 0) : 0;
        int p2 = parts.length > 2 ? parseSafeInt(parts[2], 0) : 0;

        // New Mojang year-based scheme (e.g. 26.1, 26.2, 26.3+)
        if (p0 >= 25) {
            return 25;
        }
        if (p0 == 1) {
            if (p1 <= 16) return 8;
            if (p1 <= 19) return 17;
            if (p1 == 20 && p2 <= 4) return 17;
            return 25; // 1.20.5+ and 1.21.x run great on Java 21 / GraalVM 25
        }
        return 25;
    }

    private static int probeJavaMajor(Path javaBin) {
        if (javaBin == null || !Files.isRegularFile(javaBin)) return 0;
        try {
            ProcessBuilder pb = new ProcessBuilder(javaBin.toAbsolutePath().toString(), "-Xmx32M", "-version");
            pb.redirectErrorStream(true);
            Process p = pb.start();
            StringBuilder out = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) out.append(line).append('\n');
            }
            p.waitFor();
            Matcher m = Pattern.compile("version \"([^\"]+)\"").matcher(out.toString());
            if (m.find()) {
                String ver = m.group(1);
                if (ver.startsWith("1.")) {
                    return parseSafeInt(ver.substring(2).split("[._-]")[0], 0);
                }
                return parseSafeInt(ver.split("[._+-]")[0], 0);
            }
        } catch (Exception ignored) {
        }
        return 0;
    }

    private static boolean matchesJavaRequirement(int foundMajor, int reqMajor) {
        if (foundMajor <= 0) return false;
        if (reqMajor == 8) return foundMajor == 8;
        if (reqMajor == 17) return foundMajor >= 17 && foundMajor <= 21;
        return foundMajor >= 21;
    }

    private static String findJavaInDir(Path dir, int reqMajor) {
        if (dir == null || !Files.exists(dir)) return null;
        String target = "windows".equals(getOsType()) ? "java.exe" : "java";
        try (var stream = Files.walk(dir, 6)) {
            List<Path> candidates = new ArrayList<>();
            stream.filter(p -> Files.isRegularFile(p)
                            && p.getFileName().toString().equalsIgnoreCase(target)
                            && p.getParent() != null
                            && "bin".equalsIgnoreCase(p.getParent().getFileName().toString()))
                    .forEach(candidates::add);
            for (Path c : candidates) {
                int major = probeJavaMajor(c);
                if (matchesJavaRequirement(major, reqMajor)) {
                    return c.toAbsolutePath().toString();
                }
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static String findJavaForServer(String mcVersion) {
        int reqMajor = getRequiredJavaMajor(mcVersion);
        Path slotDir = runtimeDir.resolve("jdk" + reqMajor);
        String inSlot = findJavaInDir(slotDir, reqMajor);
        if (inSlot != null) return inSlot;

        String inRuntime = findJavaInDir(runtimeDir, reqMajor);
        if (inRuntime != null) return inRuntime;

        String target = "windows".equals(getOsType()) ? "java.exe" : "java";
        Path currentJvm = Paths.get(System.getProperty("java.home", ""), "bin", target);
        if (Files.isRegularFile(currentJvm) && matchesJavaRequirement(probeJavaMajor(currentJvm), reqMajor)) {
            return currentJvm.toAbsolutePath().toString();
        }
        return null;
    }

    private static boolean isMuslLinux() {
        if (!"linux".equals(getOsType())) return false;
        return Files.exists(Paths.get("/lib/ld-musl-x86_64.so.1"))
                || Files.exists(Paths.get("/lib/ld-musl-aarch64.so.1"));
    }

    private static void ensureServerJava(String mcVersion) throws Exception {
        if (findJavaForServer(mcVersion) != null) return;

        int reqMajor = getRequiredJavaMajor(mcVersion);
        Path slotDir = runtimeDir.resolve("jdk" + reqMajor);
        Files.createDirectories(slotDir);

        String os = getOsType();
        String arch = getArch();
        String downloadUrl = null;
        String fileName = null;

        if (reqMajor >= 21 && !isMuslLinux()) {
            taskMessage = "Dang tai GraalVM Community JDK 25 (toi uu cho MeowIce Flags)...";
            String apiUrl = "https://api.github.com/repos/graalvm/graalvm-ce-builds/releases/latest";
            String assetMatch = null;
            if ("windows".equals(os) && !"aarch64".equals(arch)) assetMatch = "windows-x64_bin.zip";
            else if ("linux".equals(os) && "aarch64".equals(arch)) assetMatch = "linux-aarch64_bin.tar.gz";
            else if ("linux".equals(os)) assetMatch = "linux-x64_bin.tar.gz";
            else if ("macos".equals(os) && "aarch64".equals(arch)) assetMatch = "macos-aarch64_bin.tar.gz";

            if (assetMatch != null) {
                try {
                    Map<?, ?> rel = (Map<?, ?>) Json.parse(httpGet(apiUrl));
                    List<?> assets = (List<?>) rel.get("assets");
                    if (assets != null) {
                        for (Object aObj : assets) {
                            Map<?, ?> a = (Map<?, ?>) aObj;
                            String name = String.valueOf(a.get("name"));
                            if (name.endsWith(assetMatch)) {
                                downloadUrl = String.valueOf(a.get("browser_download_url"));
                                fileName = name;
                                break;
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
        }

        if (downloadUrl == null) {
            int adoptiumVer = (reqMajor == 8) ? 8 : (reqMajor == 17 ? 17 : 21);
            taskMessage = "Dang tai Eclipse Temurin JDK " + adoptiumVer + " tuong thich MC " + mcVersion + "...";
            String adOs = "macos".equals(os) ? "mac" : (isMuslLinux() ? "alpine-linux" : os);
            String adArch = "aarch64".equals(arch) ? "aarch64" : "x64";
            String ext = "windows".equals(os) ? "zip" : "tar.gz";
            downloadUrl = "https://api.adoptium.net/v3/binary/latest/" + adoptiumVer + "/ga/" + adOs + "/" + adArch + "/jdk/hotspot/normal/eclipse";
            fileName = "temurin-jdk" + adoptiumVer + "." + ext;
        }

        Path archive = slotDir.resolve(fileName);
        downloadFile(downloadUrl, archive);
        taskMessage = "Dang giai nen Java vao runtime/jdk" + reqMajor + "/...";
        if (fileName.endsWith(".zip")) {
            unzip(archive, slotDir);
        } else {
            runCommand(slotDir, "tar", "-xzf", archive.toAbsolutePath().toString());
        }
        Files.deleteIfExists(archive);
        setExecutableInBin(slotDir);
    }

    private static void setExecutableInBin(Path dir) {
        if ("windows".equals(getOsType())) return;
        try (var stream = Files.walk(dir, 5)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> p.getParent() != null && "bin".equalsIgnoreCase(p.getParent().getFileName().toString()))
                    .forEach(p -> p.toFile().setExecutable(true));
        } catch (IOException ignored) {
        }
    }

    // ==================== SERVER LOADER & LEAFMC / FORGE / MODRINTH ====================

    private static void installServerLoader(String ver, String loader, Map<String, Object> cfg) throws Exception {
        ensureEulaAndProperties();
        String javaBin = findJavaForServer(ver);
        Path jarOut = serverDir.resolve("server.jar");
        cfg.put("server_jar", "server.jar");

        switch (loader.toLowerCase(Locale.ROOT)) {
            case "fabric": {
                List<?> loaders = (List<?>) Json.parse(httpGet("https://meta.fabricmc.net/v2/versions/loader"));
                List<?> installers = (List<?>) Json.parse(httpGet("https://meta.fabricmc.net/v2/versions/installer"));
                String loaderVer = String.valueOf(((Map<?, ?>) loaders.get(0)).get("version"));
                String instVer = String.valueOf(((Map<?, ?>) installers.get(0)).get("version"));
                String url = "https://meta.fabricmc.net/v2/versions/loader/" + urlEnc(ver) + "/" + urlEnc(loaderVer) + "/" + urlEnc(instVer) + "/server/jar";
                downloadFile(url, jarOut);
                break;
            }
            case "paper": {
                Object parsed = Json.parse(httpGet("https://fill.papermc.io/v3/projects/paper/versions/" + urlEnc(ver) + "/builds"));
                List<?> builds = (List<?>) parsed;
                if (builds == null || builds.isEmpty()) throw new IllegalStateException("Khong co ban Paper cho MC " + ver);
                Map<?, ?> latest = (Map<?, ?>) builds.get(0);
                Map<?, ?> downloads = (Map<?, ?>) latest.get("downloads");
                Map<?, ?> def = (Map<?, ?>) downloads.get("server:default");
                String url = String.valueOf(def.get("url"));
                downloadFile(url, jarOut);
                break;
            }
            case "purpur": {
                String url = "https://api.purpurmc.org/v2/purpur/" + urlEnc(ver) + "/latest/download";
                downloadFile(url, jarOut);
                break;
            }
            case "leaf": {
                // Fixed BUG-02: Official Winds-Studio/Leaf GitHub Releases API (replaces dead api.leafmc.one)
                String tagUrl = "https://api.github.com/repos/Winds-Studio/Leaf/releases/tags/ver-" + urlEnc(ver);
                Map<?, ?> rel;
                try {
                    rel = (Map<?, ?>) Json.parse(httpGet(tagUrl));
                } catch (Exception e) {
                    List<String> avail = fetchAvailableLeafVersions();
                    String hint = avail.isEmpty() ? "" : " Cac ban LeafMC hien co: " + String.join(", ", avail);
                    throw new IllegalStateException("LeafMC chua ho tro phien ban " + ver + "." + hint);
                }
                List<?> assets = (List<?>) rel.get("assets");
                String dlUrl = null;
                if (assets != null) {
                    for (Object aObj : assets) {
                        Map<?, ?> a = (Map<?, ?>) aObj;
                        String name = String.valueOf(a.get("name"));
                        if (name.startsWith("leaf-") && name.endsWith(".jar")) {
                            dlUrl = String.valueOf(a.get("browser_download_url"));
                            break;
                        }
                    }
                }
                if (dlUrl == null) throw new IllegalStateException("Khong tim thay file .jar trong ban phat hanh LeafMC " + ver);
                downloadFile(dlUrl, jarOut);
                break;
            }
            case "neoforge": {
                if (javaBin == null) throw new IllegalStateException("Can co Java truoc khi cai NeoForge.");
                Map<?, ?> nf = (Map<?, ?>) Json.parse(httpGet("https://maven.neoforged.net/api/maven/versions/releases/net/neoforged/neoforge"));
                List<?> all = (List<?>) nf.get("versions");
                String prefix = toNeoForgePrefix(ver);
                String match = null;
                if (all != null) {
                    for (Object o : all) {
                        String s = String.valueOf(o);
                        if (s.startsWith(prefix)) match = s;
                    }
                }
                if (match == null) throw new IllegalStateException("Khong tim thay NeoForge cho MC " + ver);
                String url = "https://maven.neoforged.net/releases/net/neoforged/neoforge/" + match + "/neoforge-" + match + "-installer.jar";
                Path inst = serverDir.resolve("neoforge-installer.jar");
                downloadFile(url, inst);
                taskMessage = "Dang chay trinh cai dat NeoForge " + match + "...";
                runCommand(serverDir, javaBin, "-jar", inst.toAbsolutePath().toString(), "--installServer");
                Files.deleteIfExists(inst);
                break;
            }
            case "forge": {
                if (javaBin == null) throw new IllegalStateException("Can co Java truoc khi cai Forge.");
                Map<?, ?> promos = (Map<?, ?>) ((Map<?, ?>) Json.parse(httpGet("https://files.minecraftforge.net/net/minecraftforge/forge/promotions_slim.json"))).get("promos");
                Object fv = promos.get(ver + "-recommended");
                if (fv == null) fv = promos.get(ver + "-latest");
                if (fv == null) throw new IllegalStateException("Khong tim thay Forge cho MC " + ver);
                String fullVer = ver + "-" + fv;
                String url = "https://maven.minecraftforge.net/net/minecraftforge/forge/" + fullVer + "/forge-" + fullVer + "-installer.jar";
                Path inst = serverDir.resolve("forge-installer.jar");
                downloadFile(url, inst);
                taskMessage = "Dang chay trinh cai dat Forge " + fullVer + "...";
                runCommand(serverDir, javaBin, "-jar", inst.toAbsolutePath().toString(), "--installServer");
                Files.deleteIfExists(inst);

                // Legacy Forge (<= 1.16.5) creates forge-<fullVer>.jar instead of @unix_args.txt
                if (findForgeArgsFile("unix_args.txt") == null && findForgeArgsFile("win_args.txt") == null) {
                    try (var stream = Files.list(serverDir)) {
                        Optional<Path> legacyJar = stream.filter(p -> {
                            String n = p.getFileName().toString();
                            return n.startsWith("forge-" + ver) && n.endsWith(".jar") && !n.contains("installer");
                        }).findFirst();
                        if (legacyJar.isPresent()) {
                            cfg.put("server_jar", legacyJar.get().getFileName().toString());
                        }
                    }
                }
                break;
            }
            case "vanilla": {
                Map<?, ?> manifest = (Map<?, ?>) Json.parse(httpGet("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"));
                List<?> versions = (List<?>) manifest.get("versions");
                String vUrl = null;
                if (versions != null) {
                    for (Object o : versions) {
                        Map<?, ?> m = (Map<?, ?>) o;
                        if (ver.equals(m.get("id"))) {
                            vUrl = String.valueOf(m.get("url"));
                            break;
                        }
                    }
                }
                if (vUrl == null) throw new IllegalStateException("Khong tim thay Vanilla MC " + ver);
                Map<?, ?> vJson = (Map<?, ?>) Json.parse(httpGet(vUrl));
                Map<?, ?> dl = (Map<?, ?>) ((Map<?, ?>) vJson.get("downloads")).get("server");
                downloadFile(String.valueOf(dl.get("url")), jarOut);
                break;
            }
            default:
                throw new IllegalArgumentException("Loader khong hop le: " + loader);
        }
    }

    private static List<String> fetchAvailableLeafVersions() {
        List<String> res = new ArrayList<>();
        try {
            List<?> rels = (List<?>) Json.parse(httpGet("https://api.github.com/repos/Winds-Studio/Leaf/releases?per_page=15"));
            if (rels != null) {
                for (Object o : rels) {
                    Map<?, ?> r = (Map<?, ?>) o;
                    String tag = String.valueOf(r.get("tag_name"));
                    if (tag.startsWith("ver-")) res.add(tag.substring(4));
                }
            }
        } catch (Exception ignored) {
        }
        return res;
    }

    private static void installPlayit() throws Exception {
        taskMessage = "Dang tai Playit.gg agent moi nhat...";
        String os = getOsType();
        String arch = getArch();

        List<String> candidateNames = new ArrayList<>();
        if ("windows".equals(os)) {
            candidateNames.add("playit-windows-x86_64-signed.exe");
            candidateNames.add("playit-windows-x86_64.exe");
        } else if ("macos".equals(os)) {
            candidateNames.add("playit-macos-universal.tar.gz");
        } else if ("aarch64".equals(arch)) {
            candidateNames.add("playit-linux-aarch64");
            candidateNames.add("playit-cli-linux-aarch64");
        } else {
            candidateNames.add("playit-linux-amd64");
            candidateNames.add("playit-cli-linux-amd64");
        }

        String dlUrl = null;
        try {
            Map<?, ?> rel = (Map<?, ?>) Json.parse(httpGet("https://api.github.com/repos/playit-cloud/playit-agent/releases/latest"));
            List<?> assets = (List<?>) rel.get("assets");
            if (assets != null) {
                for (String cand : candidateNames) {
                    for (Object aObj : assets) {
                        Map<?, ?> a = (Map<?, ?>) aObj;
                        if (cand.equals(a.get("name"))) {
                            dlUrl = String.valueOf(a.get("browser_download_url"));
                            break;
                        }
                    }
                    if (dlUrl != null) break;
                }
            }
        } catch (Exception ignored) {
        }

        if (dlUrl == null) {
            dlUrl = "https://github.com/playit-cloud/playit-agent/releases/latest/download/" + candidateNames.get(0);
        }

        if ("macos".equals(os)) {
            Path tgz = playitDir.resolve("playit-macos-universal.tar.gz");
            downloadFile(dlUrl, tgz);
            runCommand(playitDir, "tar", "-xzf", tgz.toAbsolutePath().toString());
            Files.deleteIfExists(tgz);
            Path bin = findPlayitBinary();
            if (bin != null) bin.toFile().setExecutable(true);
        } else {
            String outName = "windows".equals(os) ? "playit.exe" : "playit";
            Path out = playitDir.resolve(outName);
            downloadFile(dlUrl, out);
            out.toFile().setExecutable(true);
        }
    }

    public static List<String> getCompatibleModrinthLoaders(String loader) {
        String l = loader == null ? "fabric" : loader.toLowerCase(Locale.ROOT);
        switch (l) {
            case "leaf":
                return Arrays.asList("leaf", "purpur", "paper", "spigot", "bukkit");
            case "purpur":
                return Arrays.asList("purpur", "paper", "spigot", "bukkit");
            case "paper":
                return Arrays.asList("paper", "spigot", "bukkit");
            case "neoforge":
                return Collections.singletonList("neoforge");
            case "forge":
                return Collections.singletonList("forge");
            default:
                return Collections.singletonList(l);
        }
    }

    private static String installFromModrinth(String slug, String mcVersion, String loader, Path targetDir) throws Exception {
        List<String> compatLoaders = getCompatibleModrinthLoaders(loader);
        List<String> quotedLoaders = new ArrayList<>();
        for (String cl : compatLoaders) quotedLoaders.add("\"" + cl + "\"");

        String loadersParam = "[" + String.join(",", quotedLoaders) + "]";
        String versParam = "[\"" + mcVersion + "\"]";
        String url = "https://api.modrinth.com/v2/project/" + urlEnc(slug) + "/version?loaders=" + urlEnc(loadersParam)
                + "&game_versions=" + urlEnc(versParam);

        List<?> versions = (List<?>) Json.parse(httpGet(url));
        if (versions == null || versions.isEmpty()) {
            throw new IllegalStateException("Mod/Plugin '" + slug + "' chua co ban tuong thich cho MC " + mcVersion + " (" + loader.toUpperCase(Locale.ROOT) + ").");
        }

        Map<?, ?> chosen = pickModrinthVersionByPriority(versions, mcVersion, compatLoaders);
        if (chosen == null) {
            throw new IllegalStateException("Khong tim thay file '" + slug + "' tuong thich MC " + mcVersion + " (" + loader + ").");
        }

        List<?> files = (List<?>) chosen.get("files");
        if (files == null || files.isEmpty()) throw new IllegalStateException("Phien ban Modrinth khong chua file .jar");
        Map<?, ?> f = (Map<?, ?>) files.get(0);
        for (Object fo : files) {
            Map<?, ?> fm = (Map<?, ?>) fo;
            if (Boolean.TRUE.equals(fm.get("primary"))) {
                f = fm;
                break;
            }
        }
        String fileUrl = String.valueOf(f.get("url"));
        String fileName = sanitizeFilename(String.valueOf(f.get("filename")));
        downloadFile(fileUrl, targetDir.resolve(fileName));
        return fileName;
    }

    private static Map<?, ?> pickModrinthVersionByPriority(List<?> versions, String mcVersion, List<String> loaderPriority) {
        for (String targetLoader : loaderPriority) {
            for (Object vObj : versions) {
                Map<?, ?> v = (Map<?, ?>) vObj;
                List<?> loaders = (List<?>) v.get("loaders");
                List<?> gvs = (List<?>) v.get("game_versions");
                boolean loaderOk = loaders != null && loaders.stream().anyMatch(l -> targetLoader.equalsIgnoreCase(String.valueOf(l)));
                boolean verOk = gvs != null && gvs.stream().anyMatch(g -> mcVersion.equals(String.valueOf(g)));
                if (loaderOk && verOk) return v;
            }
        }
        return null;
    }

    // ==================== JVM FLAGS (COMPATIBLE WITH JDK 8 / 17 / 21-25 & ARM64) ====================

    public static List<String> getFlagsList(Map<String, Object> cfg) {
        String profile = getStr(cfg, "flag_profile", "meowice_g1gc");
        String mcVer = getStr(cfg, "mc_version", "1.21.11");
        int reqJava = getRequiredJavaMajor(mcVer);
        int ramMax = clampInt(getInt(cfg, "ram_max_mb", 6144), 512, 131072);
        boolean isArm64 = "aarch64".equals(getArch());

        List<String> flags = new ArrayList<>();
        if ("default".equals(profile)) {
            return flags;
        }

        // Legacy JDK 8 / 17 safe HotSpot G1GC tuning (avoids jdk.incubator.vector boot crash on JDK 8/11)
        if (reqJava < 21) {
            Collections.addAll(flags,
                    "-XX:+UseG1GC", "-XX:+ParallelRefProcEnabled", "-XX:MaxGCPauseMillis=200",
                    "-XX:+UnlockExperimentalVMOptions", "-XX:+IgnoreUnrecognizedVMOptions",
                    "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch",
                    "-XX:G1NewSizePercent=30", "-XX:G1MaxNewSizePercent=40",
                    "-XX:G1HeapRegionSize=8M", "-XX:G1ReservePercent=20",
                    "-XX:G1HeapWastePercent=5", "-XX:G1MixedGCCountTarget=4",
                    "-XX:InitiatingHeapOccupancyPercent=15", "-XX:G1MixedGCLiveThresholdPercent=90",
                    "-XX:G1RSetUpdatingPauseTimePercent=5", "-XX:SurvivorRatio=32",
                    "-XX:+PerfDisableSharedMem", "-XX:MaxTenuringThreshold=1",
                    "-Dfile.encoding=UTF-8"
            );
            if (reqJava >= 17) {
                flags.add("--add-modules=jdk.incubator.vector");
            }
            return flags;
        }

        if ("etil_flags".equals(profile)) {
            boolean highRam = ramMax > 12288;
            Collections.addAll(flags,
                    "-XX:+UseG1GC", "-XX:+ParallelRefProcEnabled", "-XX:MaxGCPauseMillis=200",
                    "-XX:+UnlockExperimentalVMOptions", "-XX:+UnlockDiagnosticVMOptions", "-XX:+IgnoreUnrecognizedVMOptions",
                    "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch",
                    "-XX:G1NewSizePercent=" + (highRam ? "40" : "30"),
                    "-XX:G1MaxNewSizePercent=" + (highRam ? "50" : "40"),
                    "-XX:G1HeapRegionSize=" + (highRam ? "16M" : "8M"),
                    "-XX:G1ReservePercent=" + (highRam ? "15" : "20"),
                    "-XX:G1HeapWastePercent=5", "-XX:G1MixedGCCountTarget=4",
                    "-XX:InitiatingHeapOccupancyPercent=" + (highRam ? "20" : "15"),
                    "-XX:G1MixedGCLiveThresholdPercent=90", "-XX:G1RSetUpdatingPauseTimePercent=5",
                    "-XX:SurvivorRatio=32", "-XX:+PerfDisableSharedMem", "-XX:MaxTenuringThreshold=1",
                    "-XX:-UseBiasedLocking", "-XX:UseAVX=3", "-XX:+UseStringDeduplication",
                    "-XX:+UseFastUnorderedTimeStamps", "-XX:+UseAES", "-XX:+UseAESIntrinsics",
                    "-XX:UseSSE=4", "-XX:+UseFMA", "-XX:AllocatePrefetchStyle=1",
                    "-XX:+UseLoopPredicate", "-XX:+RangeCheckElimination", "-XX:+EliminateLocks",
                    "-XX:+DoEscapeAnalysis", "-XX:+UseCodeCacheFlushing", "-XX:+SegmentedCodeCache",
                    "-XX:+UseFastJNIAccessors", "-XX:+OptimizeStringConcat", "-XX:+UseCompressedOops",
                    "-XX:+UseThreadPriorities", "-XX:+OmitStackTraceInFastThrow",
                    "-XX:+TrustFinalNonStaticFields", "-XX:ThreadPriorityPolicy=1",
                    "-XX:+UseInlineCaches", "-XX:+RewriteBytecodes", "-XX:+RewriteFrequentPairs",
                    "-XX:+UseNUMA", "-XX:-DontCompileHugeMethods", "-XX:+UseFPUForSpilling",
                    "-XX:+UseFastStosb", "-XX:+UseNewLongLShift", "-XX:+UseVectorCmov",
                    "-XX:+UseXMMForArrayCopy", "-XX:+UseXmmI2D", "-XX:+UseXmmI2F",
                    "-XX:+UseXmmLoadAndClearUpper", "-XX:+UseXmmRegToRegMoveAll",
                    "-Dfile.encoding=UTF-8", "-Djava.security.egd=file:/dev/urandom",
                    "--add-modules=jdk.incubator.vector"
            );
            if (isArm64) {
                Set<String> x86Only = new HashSet<>(Arrays.asList(
                        "-XX:+UseFastStosb", "-XX:+UseXmmI2D", "-XX:+UseXmmI2F",
                        "-XX:+UseXmmLoadAndClearUpper", "-XX:+UseXmmRegToRegMoveAll",
                        "-XX:UseAVX=3", "-XX:UseSSE=4"
                ));
                flags.removeIf(x86Only::contains);
            }
            return flags;
        }

        if ("aikar".equals(profile)) {
            Collections.addAll(flags,
                    "--add-modules=jdk.incubator.vector",
                    "-XX:+UseG1GC", "-XX:+ParallelRefProcEnabled", "-XX:MaxGCPauseMillis=200",
                    "-XX:+UnlockExperimentalVMOptions", "-XX:+IgnoreUnrecognizedVMOptions",
                    "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch",
                    "-XX:G1NewSizePercent=30", "-XX:G1MaxNewSizePercent=40",
                    "-XX:G1HeapRegionSize=8M", "-XX:G1ReservePercent=20",
                    "-XX:G1HeapWastePercent=5", "-XX:G1MixedGCCountTarget=4",
                    "-XX:InitiatingHeapOccupancyPercent=15", "-XX:G1MixedGCLiveThresholdPercent=90",
                    "-XX:G1RSetUpdatingPauseTimePercent=5", "-XX:SurvivorRatio=32",
                    "-XX:+PerfDisableSharedMem", "-XX:MaxTenuringThreshold=1",
                    "-Dusing.aikars.flags=https://mcflags.emc.gs", "-Daikars.new.flags=true"
            );
            return flags;
        }

        // MeowIce Flags (G1GC or ZGC) - GraalVM CE 25 & Temurin 21+ compatible
        flags.add("--add-modules=jdk.incubator.vector");
        if ("meowice_zgc".equals(profile)) {
            int softMax = Math.max(1024, ramMax - 2048);
            Collections.addAll(flags,
                    "-XX:+UseZGC", "-XX:-ZProactive", "-XX:SoftMaxHeapSize=" + softMax + "M",
                    "-XX:+UnlockExperimentalVMOptions", "-XX:+UnlockDiagnosticVMOptions", "-XX:+IgnoreUnrecognizedVMOptions",
                    "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch", "-XX:+PerfDisableSharedMem", "-XX:+UseNUMA",
                    "-XX:-DontCompileHugeMethods", "-XX:MaxNodeLimit=240000", "-XX:NodeLimitFudgeFactor=8000",
                    "-XX:ReservedCodeCacheSize=400M", "-XX:NonNMethodCodeHeapSize=12M",
                    "-XX:ProfiledCodeHeapSize=194M", "-XX:NonProfiledCodeHeapSize=194M",
                    "-XX:NmethodSweepActivity=1", "-XX:+UseCriticalJavaThreadPriority",
                    "-XX:AllocatePrefetchStyle=1", "-XX:+AlwaysActAsServerClassMachine",
                    "-XX:+UseTransparentHugePages", "-XX:LargePageSizeInBytes=2M", "-XX:+UseLargePages",
                    "-XX:+EagerJVMCI", "-XX:+UseStringDeduplication"
            );
        } else {
            Collections.addAll(flags,
                    "-XX:+UseG1GC", "-XX:MaxGCPauseMillis=200",
                    "-XX:+UnlockExperimentalVMOptions", "-XX:+UnlockDiagnosticVMOptions", "-XX:+IgnoreUnrecognizedVMOptions",
                    "-XX:+DisableExplicitGC", "-XX:+AlwaysPreTouch",
                    "-XX:G1NewSizePercent=28", "-XX:G1MaxNewSizePercent=50", "-XX:G1HeapRegionSize=16M",
                    "-XX:G1ReservePercent=15", "-XX:G1MixedGCCountTarget=3", "-XX:InitiatingHeapOccupancyPercent=20",
                    "-XX:G1MixedGCLiveThresholdPercent=90", "-XX:SurvivorRatio=32", "-XX:G1HeapWastePercent=5",
                    "-XX:+PerfDisableSharedMem", "-XX:G1SATBBufferEnqueueingThresholdPercent=30",
                    "-XX:G1ConcMarkStepDurationMillis=5", "-XX:G1RSetUpdatingPauseTimePercent=0",
                    "-XX:+UseNUMA", "-XX:-DontCompileHugeMethods", "-XX:MaxNodeLimit=240000",
                    "-XX:NodeLimitFudgeFactor=8000", "-XX:ReservedCodeCacheSize=400M",
                    "-XX:NonNMethodCodeHeapSize=12M", "-XX:ProfiledCodeHeapSize=194M",
                    "-XX:NonProfiledCodeHeapSize=194M", "-XX:NmethodSweepActivity=1",
                    "-XX:+UseCriticalJavaThreadPriority", "-XX:AllocatePrefetchStyle=3",
                    "-XX:+AlwaysActAsServerClassMachine", "-XX:+UseTransparentHugePages",
                    "-XX:LargePageSizeInBytes=2M", "-XX:+UseLargePages",
                    "-XX:+EagerJVMCI", "-XX:+UseStringDeduplication"
            );
        }

        Collections.addAll(flags,
                "-XX:+UseAES", "-XX:+UseAESIntrinsics", "-XX:+UseFMA", "-XX:+UseLoopPredicate",
                "-XX:+RangeCheckElimination", "-XX:+OptimizeStringConcat", "-XX:+UseCompressedOops",
                "-XX:+UseThreadPriorities", "-XX:+OmitStackTraceInFastThrow", "-XX:+RewriteBytecodes",
                "-XX:+RewriteFrequentPairs", "-XX:+UseFPUForSpilling", "-XX:+UseFastStosb",
                "-XX:+UseNewLongLShift", "-XX:+UseVectorCmov", "-XX:+UseXMMForArrayCopy",
                "-XX:+UseXmmI2D", "-XX:+UseXmmI2F", "-XX:+UseXmmLoadAndClearUpper",
                "-XX:+UseXmmRegToRegMoveAll", "-XX:+EliminateLocks", "-XX:+DoEscapeAnalysis",
                "-XX:+AlignVector", "-XX:+OptimizeFill", "-XX:+EnableVectorSupport",
                "-XX:+UseCharacterCompareIntrinsics", "-XX:+UseCopySignIntrinsic", "-XX:+UseVectorStubs",
                "-XX:UseAVX=2", "-XX:UseSSE=4", "-XX:+UseFastJNIAccessors",
                "-XX:+UseInlineCaches", "-XX:+SegmentedCodeCache", "-XX:+UseCompactObjectHeaders",
                "-Djdk.nio.maxCachedBufferSize=262144",
                "-Djdk.graal.UsePriorityInlining=true", "-Djdk.graal.Vectorization=true",
                "-Djdk.graal.OptDuplication=true", "-Djdk.graal.DetectInvertedLoopsAsCounted=true",
                "-Djdk.graal.LoopInversion=true", "-Djdk.graal.VectorizeHashes=true",
                "-Djdk.graal.StripMineNonCountedLoops=true", "-Djdk.graal.SpeculativeGuardMovement=true",
                "-Djdk.graal.TuneInlinerExploration=1", "-Djdk.graal.LoopRotation=true",
                "-Djdk.graal.CompilerConfiguration=community", "-DLeaf.enableFMA=true"
        );

        if (isArm64) {
            Set<String> x86Only = new HashSet<>(Arrays.asList(
                    "-XX:+UseFastStosb", "-XX:+UseXmmI2D", "-XX:+UseXmmI2F",
                    "-XX:+UseXmmLoadAndClearUpper", "-XX:+UseXmmRegToRegMoveAll",
                    "-XX:UseAVX=2", "-XX:UseSSE=4"
            ));
            flags.removeIf(x86Only::contains);
        }
        return flags;
    }

    private static String buildFlagsPreview(Map<String, Object> cfg) {
        int minMb = clampInt(getInt(cfg, "ram_min_mb", 4096), 512, 131072);
        int maxMb = Math.max(minMb, clampInt(getInt(cfg, "ram_max_mb", 6144), 512, 131072));
        String jar = getStr(cfg, "server_jar", "server.jar");
        String flagsStr = String.join(" ", getFlagsList(cfg));
        return "java -Xms" + minMb + "M -Xmx" + maxMb + "M " + flagsStr + " -jar " + jar + " nogui";
    }

    private static List<String> buildJavaCommandList(String javaBin, Map<String, Object> cfg) throws IOException {
        int minMb = clampInt(getInt(cfg, "ram_min_mb", 4096), 512, 131072);
        int maxMb = Math.max(minMb, clampInt(getInt(cfg, "ram_max_mb", 6144), 512, 131072));
        List<String> flags = getFlagsList(cfg);
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);

        List<String> cmd = new ArrayList<>();
        cmd.add(javaBin);

        if ("forge".equals(loader) || "neoforge".equals(loader)) {
            Path argsFile = findForgeArgsFile("windows".equals(getOsType()) ? "win_args.txt" : "unix_args.txt");
            if (argsFile != null) {
                cmd.add("@user_jvm_args.txt");
                cmd.add("@" + serverDir.relativize(argsFile).toString().replace("\\", "/"));
                cmd.add("nogui");
                return cmd;
            }
        }

        cmd.add("-Xms" + minMb + "M");
        cmd.add("-Xmx" + maxMb + "M");
        cmd.addAll(flags);
        cmd.add("-jar");
        cmd.add(getStr(cfg, "server_jar", "server.jar"));
        cmd.add("nogui");
        return cmd;
    }

    private static void generateStartupScripts(Map<String, Object> cfg) throws IOException {
        Files.createDirectories(serverDir);
        int minMb = clampInt(getInt(cfg, "ram_min_mb", 4096), 512, 131072);
        int maxMb = Math.max(minMb, clampInt(getInt(cfg, "ram_max_mb", 6144), 512, 131072));
        String mcVer = getStr(cfg, "mc_version", "1.21.11");
        int reqJava = getRequiredJavaMajor(mcVer);
        List<String> flagList = getFlagsList(cfg);
        String flagsStr = String.join(" ", flagList);
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);
        String jar = getStr(cfg, "server_jar", "server.jar");

        StringBuilder jvmArgs = new StringBuilder();
        jvmArgs.append("# Auto-generated by MC Server Manager (JDK ").append(reqJava).append(")\n");
        jvmArgs.append("-Xms").append(minMb).append("M\n");
        jvmArgs.append("-Xmx").append(maxMb).append("M\n");
        for (String f : flagList) {
            jvmArgs.append(f).append("\n");
        }
        Files.writeString(serverDir.resolve("user_jvm_args.txt"), jvmArgs.toString(), StandardCharsets.UTF_8);

        Path winArgs = findForgeArgsFile("win_args.txt");
        Path unixArgs = findForgeArgsFile("unix_args.txt");

        String winTarget = (("forge".equals(loader) || "neoforge".equals(loader)) && winArgs != null)
                ? "@user_jvm_args.txt @" + serverDir.relativize(winArgs).toString() + " nogui"
                : "-Xms" + minMb + "M -Xmx" + maxMb + "M " + flagsStr + " -jar \"" + jar + "\" nogui";

        String unixTarget = (("forge".equals(loader) || "neoforge".equals(loader)) && unixArgs != null)
                ? "@user_jvm_args.txt @" + serverDir.relativize(unixArgs).toString().replace("\\", "/") + " nogui"
                : "-Xms" + minMb + "M -Xmx" + maxMb + "M " + flagsStr + " -jar \"" + jar + "\" nogui";

        // Fixed BUG-04: UTF-8 + chcp 65001 + prefers runtime\jdk<reqJava>
        String bat = "@echo off\r\n" +
                "chcp 65001 >nul 2>&1\r\n" +
                "cd /d \"%~dp0\"\r\n" +
                "set \"JAVA_BIN=java\"\r\n" +
                "if exist \"%~dp0..\\runtime\\jdk" + reqJava + "\" (\r\n" +
                "  for /f \"delims=\" %%J in ('dir /b /s \"%~dp0..\\runtime\\jdk" + reqJava + "\\java.exe\" 2^>nul') do set \"JAVA_BIN=%%J\"\r\n" +
                ") else (\r\n" +
                "  for /f \"delims=\" %%J in ('dir /b /s \"%~dp0..\\runtime\\java.exe\" 2^>nul') do set \"JAVA_BIN=%%J\"\r\n" +
                ")\r\n" +
                "\"%JAVA_BIN%\" " + winTarget + "\r\n" +
                "pause\r\n";
        Files.writeString(serverDir.resolve("start_server.bat"), bat, StandardCharsets.UTF_8);

        // Fixed BUG-07: POSIX #!/usr/bin/env sh for Alpine (musl) & all Linux/macOS
        String sh = "#!/usr/bin/env sh\n" +
                "cd \"$(dirname \"$0\")\" || exit 1\n" +
                "JAVA_BIN=\"\"\n" +
                "if [ -d \"../runtime/jdk" + reqJava + "\" ]; then\n" +
                "  JAVA_BIN=\"$(find \"../runtime/jdk" + reqJava + "\" -type f -path '*/bin/java' 2>/dev/null | head -n 1)\"\n" +
                "fi\n" +
                "if [ -z \"$JAVA_BIN\" ] && [ -d \"../runtime\" ]; then\n" +
                "  JAVA_BIN=\"$(find ../runtime -type f -path '*/bin/java' 2>/dev/null | head -n 1)\"\n" +
                "fi\n" +
                "if [ -z \"$JAVA_BIN\" ]; then JAVA_BIN=\"java\"; fi\n" +
                "exec \"$JAVA_BIN\" " + unixTarget + "\n";
        Path shPath = serverDir.resolve("start_server.sh");
        Files.writeString(shPath, sh, StandardCharsets.UTF_8);
        shPath.toFile().setExecutable(true);
    }

    private static boolean isServerInstalled(Map<String, Object> cfg) throws IOException {
        String loader = getStr(cfg, "loader", "fabric").toLowerCase(Locale.ROOT);
        if ("forge".equals(loader) || "neoforge".equals(loader)) {
            if (findForgeArgsFile("windows".equals(getOsType()) ? "win_args.txt" : "unix_args.txt") != null) {
                return true;
            }
        }
        return Files.exists(serverDir.resolve(getStr(cfg, "server_jar", "server.jar")));
    }

    private static Path findForgeArgsFile(String filename) throws IOException {
        Path libs = serverDir.resolve("libraries");
        if (!Files.exists(libs)) return null;
        try (var stream = Files.walk(libs)) {
            return stream.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().equals(filename))
                    .findFirst().orElse(null);
        }
    }

    private static Path findPlayitBinary() {
        String os = getOsType();
        String expected = "windows".equals(os) ? "playit.exe" : "playit";
        Path direct = playitDir.resolve(expected);
        if (Files.isRegularFile(direct)) return direct;
        if (!Files.exists(playitDir)) return null;
        try (var stream = Files.walk(playitDir, 3)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                        if (n.endsWith(".toml") || n.endsWith(".log") || n.endsWith(".gz") || n.endsWith(".zip") || n.endsWith(".txt")) {
                            return false;
                        }
                        return n.equals(expected) || n.startsWith("playit");
                    })
                    .findFirst().orElse(null);
        } catch (IOException ignored) {
            return null;
        }
    }

    private static void ensureEulaAndProperties() throws IOException {
        Files.createDirectories(serverDir);
        Files.writeString(serverDir.resolve("eula.txt"), "eula=true\n", StandardCharsets.UTF_8);
        Path prop = serverDir.resolve("server.properties");
        if (!Files.exists(prop)) {
            String def = "# Minecraft Server Properties\n" +
                    "online-mode=false\n" +
                    "max-players=20\n" +
                    "gamemode=survival\n" +
                    "difficulty=normal\n" +
                    "server-port=25565\n" +
                    "view-distance=10\n" +
                    "simulation-distance=8\n" +
                    "pvp=true\n" +
                    "white-list=false\n" +
                    "motd=Minecraft Server VN - MeowIce Flags + Playit.gg\n";
            Files.writeString(prop, def, StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> readPropertiesFile(Path file) throws IOException {
        Map<String, String> map = new LinkedHashMap<>();
        if (!Files.exists(file)) return map;
        for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
            if (line.isBlank() || line.trim().startsWith("#")) continue;
            int idx = line.indexOf('=');
            if (idx > 0) {
                map.put(line.substring(0, idx).trim(), line.substring(idx + 1).trim());
            }
        }
        return map;
    }

    private static void updatePropertiesPreservingComments(Path file, Map<String, Object> updates) throws IOException {
        List<String> existing = Files.exists(file)
                ? Files.readAllLines(file, StandardCharsets.UTF_8)
                : new ArrayList<>(Collections.singletonList("# Minecraft Server Properties"));
        Set<String> touched = new HashSet<>();
        List<String> out = new ArrayList<>();

        for (String line : existing) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#") || !line.contains("=")) {
                out.add(line);
                continue;
            }
            int idx = line.indexOf('=');
            String key = line.substring(0, idx).trim();
            if (updates.containsKey(key)) {
                String cleanVal = String.valueOf(updates.get(key)).replace("\r", "").replace("\n", "");
                out.add(key + "=" + cleanVal);
                touched.add(key);
            } else {
                out.add(line);
            }
        }
        for (Map.Entry<String, Object> e : updates.entrySet()) {
            String k = e.getKey().trim();
            if (!k.isEmpty() && !touched.contains(k) && k.matches("[a-zA-Z0-9._-]+")) {
                String cleanVal = String.valueOf(e.getValue()).replace("\r", "").replace("\n", "");
                out.add(k + "=" + cleanVal);
            }
        }
        Files.writeString(file, String.join("\n", out) + "\n", StandardCharsets.UTF_8);
    }

    private static void collectJarFiles(Path dir, String folderName, List<Map<String, Object>> out) throws IOException {
        if (!Files.exists(dir)) return;
        try (var stream = Files.list(dir)) {
            stream.filter(Files::isRegularFile)
                    .filter(p -> {
                        String n = p.getFileName().toString();
                        return n.endsWith(".jar") || n.endsWith(".jar.disabled");
                    })
                    .sorted()
                    .forEach(p -> {
                        try {
                            Map<String, Object> m = new LinkedHashMap<>();
                            m.put("folder", folderName);
                            m.put("name", p.getFileName().toString());
                            m.put("size_kb", Math.max(1, Files.size(p) / 1024));
                            out.add(m);
                        } catch (IOException ignored) {
                        }
                    });
        }
    }

    private static boolean isPluginLoader(String loader) {
        return "paper".equals(loader) || "purpur".equals(loader) || "leaf".equals(loader);
    }

    private static String toNeoForgePrefix(String mcVersion) {
        String[] parts = mcVersion.split("\\.");
        if (parts.length >= 2 && "1".equals(parts[0])) {
            String minor = parts[1];
            String patch = parts.length >= 3 ? parts[2] : "0";
            return minor + "." + patch + ".";
        }
        return mcVersion + ".";
    }

    private static String sanitizeFilename(String name) {
        if (name == null || name.isEmpty()) return "";
        Path p = Paths.get(name).getFileName();
        if (p == null) return "";
        return p.toString().replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static String getOsType() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("win")) return "windows";
        if (os.contains("mac") || os.contains("darwin")) return "macos";
        return "linux";
    }

    private static String getOsDisplay() {
        return System.getProperty("os.name", "Unknown");
    }

    private static String getArch() {
        String a = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        if (a.contains("aarch64") || a.contains("arm64")) return "aarch64";
        return "amd64";
    }

    private static String httpGet(String url) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofSeconds(30))
                .GET().build();
        HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (res.statusCode() >= 400) {
            throw new IOException("HTTP " + res.statusCode() + " khi truy van " + url);
        }
        return res.body();
    }

    private static void downloadFile(String url, Path dest) throws Exception {
        Files.createDirectories(dest.getParent());
        Path tmp = dest.resolveSibling(dest.getFileName().toString() + ".part");
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", USER_AGENT)
                .timeout(Duration.ofMinutes(10))
                .GET().build();
        HttpResponse<Path> res = HTTP.send(req, HttpResponse.BodyHandlers.ofFile(tmp));
        if (res.statusCode() >= 400) {
            Files.deleteIfExists(tmp);
            throw new IOException("HTTP " + res.statusCode() + " khi tai file " + url);
        }
        Files.move(tmp, dest, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void unzip(Path zipFile, Path destDir) throws IOException {
        Path normDest = destDir.toAbsolutePath().normalize();
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path outPath = normDest.resolve(entry.getName()).normalize();
                if (!outPath.startsWith(normDest)) continue;
                if (entry.isDirectory()) {
                    Files.createDirectories(outPath);
                } else {
                    Files.createDirectories(outPath.getParent());
                    Files.copy(zis, outPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    private static void runCommand(Path dir, String... cmd) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.directory(dir.toFile());
        pb.redirectErrorStream(true);
        Process p = pb.start();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                appendLog(serverLogs, line);
            }
        }
        int code = p.waitFor();
        if (code != 0) throw new IOException("Lenh tra ve ma loi " + code);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> loadConfig() throws IOException {
        Map<String, Object> base = defaultConfigMap();
        if (!Files.exists(configFile)) return base;
        try {
            String raw = Files.readString(configFile, StandardCharsets.UTF_8);
            Object parsed = Json.parse(raw);
            if (parsed instanceof Map) {
                base.putAll((Map<String, Object>) parsed);
            }
        } catch (Exception ignored) {
        }
        return base;
    }

    private static void saveConfig(Map<String, Object> cfg) throws IOException {
        Files.writeString(configFile, Json.stringify(cfg, 2) + "\n", StandardCharsets.UTF_8);
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> readJsonBody(HttpExchange ex) throws IOException {
        byte[] rawBytes = ex.getRequestBody().readNBytes(16 * 1024 * 1024);
        String body = new String(rawBytes, StandardCharsets.UTF_8).trim();
        if (body.isEmpty()) return new LinkedHashMap<>();
        Object obj = Json.parse(body);
        return obj instanceof Map ? (Map<String, Object>) obj : new LinkedHashMap<>();
    }

    private static void sendJson(HttpExchange ex, int status, Object obj) throws IOException {
        sendRawJson(ex, status, Json.stringify(obj, 0));
    }

    private static void sendRawJson(HttpExchange ex, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void sendText(HttpExchange ex, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static Map<String, Object> mapOf(Object... kv) {
        Map<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put(String.valueOf(kv[i]), kv[i + 1]);
        }
        return m;
    }

    private static String getStr(Map<?, ?> m, String key, String def) {
        Object v = m.get(key);
        return v == null ? def : String.valueOf(v);
    }

    private static int getInt(Map<?, ?> m, String key, int def) {
        Object v = m.get(key);
        if (v instanceof Number) return ((Number) v).intValue();
        if (v != null) return parseSafeInt(String.valueOf(v), def);
        return def;
    }

    private static int parseSafeInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    private static int clampInt(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private static Map<String, String> parseQuery(String q) {
        Map<String, String> map = new LinkedHashMap<>();
        if (q == null || q.isEmpty()) return map;
        for (String pair : q.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                map.put(urlDec(pair.substring(0, idx)), urlDec(pair.substring(idx + 1)));
            }
        }
        return map;
    }

    private static String urlEnc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String urlDec(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    // ==================== HARDENED MINIMAL JSON PARSER & SERIALIZER ====================

    static class Json {
        private final String s;
        private int pos = 0;

        Json(String s) {
            if (s == null) {
                this.s = "";
            } else if (s.startsWith("\uFEFF")) {
                this.s = s.substring(1);
            } else {
                this.s = s;
            }
        }

        static Object parse(String s) {
            return new Json(s).readVal();
        }

        private void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
        }

        private Object readVal() {
            skipWs();
            if (pos >= s.length()) return null;
            char c = s.charAt(pos);
            if (c == '{') return readObj();
            if (c == '[') return readArr();
            if (c == '"') return readStr();
            if (s.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
            if (s.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
            if (s.startsWith("null", pos)) { pos += 4; return null; }
            return readNum();
        }

        private Map<String, Object> readObj() {
            Map<String, Object> m = new LinkedHashMap<>();
            pos++;
            skipWs();
            if (pos < s.length() && s.charAt(pos) == '}') { pos++; return m; }
            while (pos < s.length()) {
                skipWs();
                if (pos >= s.length() || s.charAt(pos) != '"') {
                    throw new IllegalArgumentException("JSON object key khong hop le tai vi tri " + pos);
                }
                String key = readStr();
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ':') pos++;
                Object val = readVal();
                m.put(key, val);
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ',') { pos++; continue; }
                if (pos < s.length() && s.charAt(pos) == '}') { pos++; break; }
                break;
            }
            return m;
        }

        private List<Object> readArr() {
            List<Object> list = new ArrayList<>();
            pos++;
            skipWs();
            if (pos < s.length() && s.charAt(pos) == ']') { pos++; return list; }
            while (pos < s.length()) {
                list.add(readVal());
                skipWs();
                if (pos < s.length() && s.charAt(pos) == ',') { pos++; continue; }
                if (pos < s.length() && s.charAt(pos) == ']') { pos++; break; }
                break;
            }
            return list;
        }

        private String readStr() {
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') return sb.toString();
                if (c == '\\' && pos < s.length()) {
                    char e = s.charAt(pos++);
                    if (e == '"' || e == '\\' || e == '/') sb.append(e);
                    else if (e == 'b') sb.append('\b');
                    else if (e == 'f') sb.append('\f');
                    else if (e == 'n') sb.append('\n');
                    else if (e == 'r') sb.append('\r');
                    else if (e == 't') sb.append('\t');
                    else if (e == 'u' && pos + 4 <= s.length()) {
                        sb.append((char) Integer.parseInt(s.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }

        private Number readNum() {
            int start = pos;
            while (pos < s.length()) {
                char c = s.charAt(pos);
                if (Character.isDigit(c) || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') pos++;
                else break;
            }
            String num = s.substring(start, pos).trim();
            if (num.isEmpty()) {
                throw new IllegalArgumentException("Ky tu JSON khong hop le tai vi tri " + start);
            }
            try {
                if (num.contains(".") || num.contains("e") || num.contains("E")) return Double.parseDouble(num);
                return Long.parseLong(num);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("So JSON khong hop le: " + num);
            }
        }

        static String stringify(Object obj, int indent) {
            StringBuilder sb = new StringBuilder();
            writeVal(sb, obj, indent, 0);
            return sb.toString();
        }

        private static void writeVal(StringBuilder sb, Object obj, int indent, int depth) {
            if (obj == null) sb.append("null");
            else if (obj instanceof Boolean || obj instanceof Number) sb.append(obj);
            else if (obj instanceof Map) {
                Map<?, ?> m = (Map<?, ?>) obj;
                sb.append('{');
                int i = 0;
                for (Map.Entry<?, ?> e : m.entrySet()) {
                    if (i++ > 0) sb.append(',');
                    if (indent > 0) sb.append('\n').append(" ".repeat((depth + 1) * indent));
                    writeStr(sb, String.valueOf(e.getKey()));
                    sb.append(indent > 0 ? ": " : ":");
                    writeVal(sb, e.getValue(), indent, depth + 1);
                }
                if (indent > 0 && !m.isEmpty()) sb.append('\n').append(" ".repeat(depth * indent));
                sb.append('}');
            } else if (obj instanceof Collection) {
                Collection<?> c = (Collection<?>) obj;
                sb.append('[');
                int i = 0;
                for (Object item : c) {
                    if (i++ > 0) sb.append(',');
                    if (indent > 0) sb.append('\n').append(" ".repeat((depth + 1) * indent));
                    writeVal(sb, item, indent, depth + 1);
                }
                if (indent > 0 && !c.isEmpty()) sb.append('\n').append(" ".repeat(depth * indent));
                sb.append(']');
            } else {
                writeStr(sb, String.valueOf(obj));
            }
        }

        private static void writeStr(StringBuilder sb, String str) {
            sb.append('"');
            for (int i = 0; i < str.length(); i++) {
                char c = str.charAt(i);
                if (c == '"') sb.append("\\\"");
                else if (c == '\\') sb.append("\\\\");
                else if (c == '\n') sb.append("\\n");
                else if (c == '\r') sb.append("\\r");
                else if (c == '\t') sb.append("\\t");
                else if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                else sb.append(c);
            }
            sb.append('"');
        }
    }
}
