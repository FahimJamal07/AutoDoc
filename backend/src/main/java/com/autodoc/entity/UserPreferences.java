package com.autodoc.entity;

import com.autodoc.entity.enums.Theme;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.hypersistence.utils.hibernate.type.json.JsonBinaryType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.HashMap;
import java.util.Map;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Type;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "user_preferences")
public class UserPreferences extends BaseEntity {

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Theme theme = Theme.SYSTEM;

    @Size(max = 80)
    @Column(name = "default_template", nullable = false, length = 80)
    private String defaultTemplate = "STANDARD";

    @Size(max = 40)
    @Column(name = "default_tone", nullable = false, length = 40)
    private String defaultTone = "technical";

    @Min(5)
    @Column(name = "auto_save_interval_seconds", nullable = false)
    private Integer autoSaveIntervalSeconds = 30;

    @Type(JsonBinaryType.class)
    @Column(name = "editor_settings", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> editorSettings = new HashMap<>();

    @Type(JsonBinaryType.class)
    @Column(name = "notification_settings", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> notificationSettings = new HashMap<>();
}
