package com.itxinfei.cabinet.config;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.SimpleJsonpMapper;
import co.elastic.clients.transport.rest5_client.Rest5ClientTransport;
import co.elastic.clients.transport.rest5_client.low_level.Rest5Client;
import org.apache.hc.core5.http.HttpHost;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Elasticsearch 9.x 客户端配置。
 *
 * <p>替代已废弃的 {@code RestHighLevelClient}（ES 9 已彻底移除）：统一使用
 * 官方 {@code elasticsearch-java} 客户端。
 *
 * <p>地址从 {@code xinfei.elasticsearch.uris} 读取，缺省指向部署环境节点
 * （见《部署手册-中间件与数据.md》）。若目标集群开启安全认证，再在此处补 username/password。
 */
@Configuration
public class ElasticsearchConfig {

    /** 集群地址，多个用逗号分隔，例如 http://192.168.20.88:9200 */
    private final String uris;

    public ElasticsearchConfig(
            @Value("${xinfei.elasticsearch.uris:http://192.168.20.88:9200}") String uris) {
        this.uris = uris;
    }

    /**
     * 传输层。{@code ElasticsearchClient} 自身没有 close()，因此 destroyMethod 挂在这里。
     */
    @Bean(destroyMethod = "close")
    public Rest5ClientTransport elasticsearchTransport() {
        try {
            Rest5Client restClient = Rest5Client.builder(HttpHost.create(uris)).build();
            return new Rest5ClientTransport(restClient, SimpleJsonpMapper.INSTANCE);
        } catch (java.net.URISyntaxException e) {
            throw new IllegalStateException("非法的 xinfei.elasticsearch.uris: " + uris, e);
        }
    }

    @Bean
    public ElasticsearchClient elasticsearchClient(Rest5ClientTransport elasticsearchTransport) {
        return new ElasticsearchClient(elasticsearchTransport);
    }
}
