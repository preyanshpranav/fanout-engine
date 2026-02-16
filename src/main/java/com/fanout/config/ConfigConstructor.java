package com.fanout.config;

import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.ConstructMapping;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;

import java.util.List;
import java.util.Map;

public class ConfigConstructor extends Constructor {

    public ConfigConstructor(LoaderOptions loaderOptions) {
        super(AppConfig.class, loaderOptions);

        this.yamlClassConstructors.put(AppConfig.class, new ConstructAppConfig());
        this.yamlClassConstructors.put(InputConfig.class, new ConstructInputConfig());
        this.yamlClassConstructors.put(SinkConfig.class, new ConstructSinkConfig());
    }

    private class ConstructAppConfig extends ConstructMapping {
        @Override
        public Object construct(Node node) {
            MappingNode mnode = (MappingNode) node;
            Map<String, Object> map = constructMapping(mnode);

            InputConfig input = (InputConfig) constructObject(InputConfig.class, map.get("input"));
            @SuppressWarnings("unchecked")
            List<SinkConfig> sinks = (List<SinkConfig>) map.get("sinks");

            return new AppConfig(input, sinks);
        }
    }

    private class ConstructInputConfig extends ConstructMapping {
        @Override
        public Object construct(Node node) {
            Map<String, Object> map = constructMapping((MappingNode) node);
            return new InputConfig(
                    (String) map.get("file"),
                    (String) map.get("format"),
                    ((Number) map.getOrDefault("batchSize", 500)).intValue()
            );
        }
    }

    private class ConstructSinkConfig extends ConstructMapping {
        @Override
        public Object construct(Node node) {
            Map<String, Object> map = constructMapping((MappingNode) node);
            return new SinkConfig(
                    (String) map.get("name"),
                    (String) map.get("type"),
                    ((Number) map.getOrDefault("rateLimitPerSec", 100)).intValue(),
                    ((Number) map.getOrDefault("queueCapacity", 10000)).intValue()
            );
        }
    }
}