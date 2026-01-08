package com.insurance.regulation.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 法规条款实体
 */
@Entity
@Table(name = "regulation_articles")
@Data
@EntityListeners(AuditingEntityListener.class)
public class RegulationArticle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "regulation_id", nullable = false)
    private Long regulationId;

    @Column(name = "article_number", nullable = false, length = 64)
    private String articleNumber; // 条款编号，如：第一百一十六条

    @Column(name = "article_title", length = 256)
    private String articleTitle;

    @Column(name = "article_content", columnDefinition = "TEXT")
    private String articleContent;

    @Column(name = "article_type", length = 32)
    private String articleType; // 禁止性条款、义务性条款、处罚性条款等

    @Column(name = "subject", length = 128)
    private String subject; // 适用对象

    @Column(name = "scope", length = 256)
    private String scope; // 适用范围

    @CreatedDate
    @Column(name = "create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}


