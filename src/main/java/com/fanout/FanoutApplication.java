public static void main(String[] args) throws Exception {
    System.out.println("High-Throughput Fan-Out Engine starting...");

    LoaderOptions options = new LoaderOptions();
    Yaml yaml = new Yaml(new ConfigConstructor(options));

    try (InputStream in = Files.newInputStream(Paths.get("src/main/resources/application.yaml"))) {
        AppConfig config = yaml.loadAs(in, AppConfig.class);
        System.out.println("Loaded configuration:");
        System.out.println("  Input file: " + config.input().file());
        System.out.println("  Format: " + config.input().format());
        System.out.println("  Sinks: " + config.sinks().size());

        // TODO: start pipeline here later
        // FanoutPipeline pipeline = new FanoutPipeline(config);
        // pipeline.run();
    }
}