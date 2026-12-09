
package com.omnichannel.broadcast.entity;

import com.omnichannel.broadcast.enums.BroadcastStatus;
import com.omnichannel.broadcast.enums.ChannelType;
import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "broadcasts",
    schema = "broadcast_db"
)
public class Broadcast {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(
        name = "name",
        nullable = false,
        length = 150
    )
    private String name;

    @Column(
        name = "message",
        nullable = false,
        columnDefinition = "TEXT"
    )
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "channel",
        nullable = false,
        length = 30
    )
    private ChannelType channel;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "status",
        nullable = false,
        length = 30
    )
    private BroadcastStatus status = BroadcastStatus.QUEUED;

    @Column(name = "total_recipients")
    private Integer totalRecipients = 0;

    @Column(name = "sent_count")
    private Integer sentCount = 0;

    @Column(name = "failed_count")
    private Integer failedCount = 0;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @OneToMany(
        mappedBy = "broadcast",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<BroadcastRecipient> recipients =
        new ArrayList<>();

    public Broadcast() {
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now =
            OffsetDateTime.now(ZoneOffset.UTC);

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }

        if (status == null) {
            status = BroadcastStatus.QUEUED;
        }

        if (totalRecipients == null) {
            totalRecipients = 0;
        }

        if (sentCount == null) {
            sentCount = 0;
        }

        if (failedCount == null) {
            failedCount = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void addRecipient(BroadcastRecipient recipient) {
        recipients.add(recipient);
        recipient.setBroadcast(this);
    }

    public void removeRecipient(BroadcastRecipient recipient) {
        recipients.remove(recipient);
        recipient.setBroadcast(null);
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ChannelType getChannel() {
        return channel;
    }

    public void setChannel(ChannelType channel) {
        this.channel = channel;
    }

    public BroadcastStatus getStatus() {
        return status;
    }

    public void setStatus(BroadcastStatus status) {
        this.status = status;
    }

    public Integer getTotalRecipients() {
        return totalRecipients;
    }

    public void setTotalRecipients(Integer totalRecipients) {
        this.totalRecipients = totalRecipients;
    }

    public Integer getSentCount() {
        return sentCount;
    }

    public void setSentCount(Integer sentCount) {
        this.sentCount = sentCount;
    }

    public Integer getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(Integer failedCount) {
        this.failedCount = failedCount;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<BroadcastRecipient> getRecipients() {
        return recipients;
    }
}
