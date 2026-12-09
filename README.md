# 🏦 Omnichannel Broadcast Microservices Architecture
## 📖 Overview

Merancang Omnichannel Broadcast membutuhkan arsitektur yang sangat scalable, asynchronous, dan fault-tolerant. Proyek Omnichannel Broadcast Engine dari Payara 7 ke WildFly 41 di Windows CMD, dengan tetap menggunakan Java 21, Maven, PrimeFaces, dan PostgreSQL.

Kita akan menggunakan deployment berbentuk WAR, bukan mengubah proyek menjadi Spring Boot. Struktur Maven yang sudah dibuat tetap bisa digunakan.

---

Saya menyarankan menggunakan Java 21 + Jakarta EE + PrimeFaces + PostgreSQL + Maven + Docker dengan pendekatan Modular Monolith.

Fokusnya bukan sekadar membuat tombol yang mengirim pesan, tetapi membuktikan bahwa kita memahami:
1. Business requirement dan business workflow.
2. REST API contract dan komunikasi antar-layer.
3. Frontend architecture menggunakan PrimeFaces.
4. Backend architecture menggunakan Java 21.
5. Asynchronous processing dan multithreading.
6. Database design dan transaction management.
7. Thread safety dan real-time progress monitoring.
8. Scalability dan resilience untuk 50.000 recipients.
Kita akan membangun prototype untuk 10 customer terlebih dahulu, tetapi desainnya mempertimbangkan kemungkinan berkembang menjadi 50.000 recipients.

# 1. Memahami Business Requirement
## 1.1. Business overview
Perusahaan membutuhkan fitur Omnichannel Broadcast Engine yang memungkinkan administrator mengirimkan pesan secara bersamaan kepada sejumlah customer melalui platform komunikasi seperti:
- WhatsApp
- Facebook Messenger
Masalah utama yang harus diselesaikan adalah external API memiliki response time yang tidak konsisten.

Contohnya:
- API WhatsApp membutuhkan waktu 1–2 detik.
- API dapat mengalami timeout.
- API dapat mengembalikan HTTP 429 Rate Limit.
- Sebagian pesan dapat gagal dikirim.
- Proses pengiriman ke banyak customer tidak boleh membuat UI menjadi freeze.
Karena itu, kita membutuhkan asynchronous message processing.

## 1.2. Functional requirements
Berikut functional requirement yang harus diimplementasikan.

| ID |	Requirement |	Description |
|----|--------------|---------------|
| FR-01 | Customer Listing	| Menampilkan 10 mock customers |
| FR-02 |	Customer Selection |	User dapat memilih beberapa customer |
| FR-03	| Broadcast Message	User | dapat memasukkan pesan broadcast|
| FR-04 |	Start Broadcast	User | dapat menjalankan broadcast |
| FR-05	| Async Processing	| Pengiriman berjalan di background thread |
| FR-06	| Message Status	| Menampilkan Pending, Processing, Sent, Failed |
| FR-07	| Progress Monitoring |	Menampilkan progress pengiriman secara berkala |
| FR-08	| Failure Simulation |	Simulasi 10% kegagalan |
| FR-09	| Retry Handling |	Menyediakan mekanisme retry untuk pesan gagal |
| FR-10	| Broadcast History |	Menyimpan histori broadcast |

Catatan: FR-03, FR-09, dan FR-10 merupakan pengembangan desain yang saya rekomendasikan. Dokumen challenge secara eksplisit hanya mewajibkan customer selection, broadcast, asynchronous processing, dan progress feedback.

## 1.3. Non-functional requirements
| Requirement | Implementation |
|-------------|----------------|
| Performance	| Background processing | 
| Scalability	| Bounded thread pool |
| Reliability |	Persistent message status |
| Maintainability |	Layered architecture |
| Security |	Input validation dan authorization |
| Thread Safety	| Database-backed state |
| Availability |	Error handling dan retry |
| Responsiveness |	AJAX dan polling |

## 1.4. Business workflow
Alur bisnis yang akan kita bangun:
Broadcast business workflow
1. User membuka Broadcast Page
   Sistem menampilkan 10 customer dari database.
2. User memilih customer
   User memilih satu atau beberapa customer melalui checkbox.
3. User memasukkan pesan
   User mengisi pesan yang ingin dikirim.
4. User menekan Start Priority Broadcast
   Frontend mengirim AJAX request tanpa full page refresh.
5. Backend membuat Broadcast Job
   Backend menyimpan broadcast dan recipient dengan status PENDING.
6. Background Worker memproses pesan
   Worker memanggil Mock Integration Service secara asynchronous.
7. Sistem memperbarui status
   Setiap recipient menjadi SENT atau FAILED.
8. Frontend memperbarui progress
   PrimeFaces melakukan AJAX polling untuk mengambil status terbaru.
9. Broadcast selesai
   
   Sistem menampilkan jumlah berhasil, gagal, dan total pesan.

## 1.5. Business process diagram


# 2. Technology Stack Selection
## 2.1. Recommended technology stack

Java 21
Backend programming language

Jakarta EE 10
CDI, Jakarta Faces, Persistence, Concurrency

PrimeFaces
JSF component library and AJAX UI

PostgreSQL
Relational database

Maven
Dependency management and build

Docker
Database and application environment

Mengapa memilih Jakarta EE?
Karena PrimeFaces berjalan di atas Jakarta Faces (JSF).

Kita bisa menggunakan:
- CDI untuk dependency injection.
- Jakarta Faces untuk managed UI lifecycle.
- Jakarta Persistence (JPA) untuk database.
- Jakarta Concurrency untuk background execution.
- JTA untuk transaction management.
Dengan demikian, kita tidak perlu mencampur Spring Boot dan Jakarta EE dalam satu aplikasi.

Application server yang direkomendasikan: Payara Server 6 sebagai pilihan untuk Java 21 dan Jakarta EE 10.

Alternatifnya adalah WildFly dengan versi yang kompatibel dengan Java 21.

# 3. System Architecture Design
Saya merekomendasikan Modular Monolith dengan Layered Architecture.

Mengapa bukan Microservices?

Karena requirement hanya membutuhkan satu aplikasi broadcast dengan satu database dan satu mock integration service. Microservices akan menambah kompleksitas deployment, komunikasi jaringan, dan distributed transaction tanpa manfaat yang sepadan untuk prototype ini.
## 3.1. High-level architecture

## 3.2. Responsibility setiap layer
| Layer	| Responsibility |
|-------|----------------|
| Presentation	| Menampilkan UI PrimeFaces |
| Managed Bean |	Mengelola state halaman |
| Controller |	Menghubungkan UI dengan use case |
| Service |	Business logic broadcast |
| Worker |	Asynchronous message processing |
| Integration |	Simulasi API eksternal |
| Repository |	Database access |
| Database |	Menyimpan customer dan broadcast |

Prinsip penting: Managed Bean tidak boleh berisi business logic pengiriman pesan.
# 4. Backend Architecture – Java 21
Sekarang kita desain backend secara lebih detail.
## 4.1. Package structure
Saya menyarankan struktur berikut:
```text
src/main/java/com/omnichannel/
│
├── config/
│   ├── DatabaseConfig.java
│   ├── ExecutorConfig.java
│   └── ApplicationConfig.java
│
├── presentation/
│   └── bean/
│       └── BroadcastView.java
│
├── controller/
│   └── BroadcastController.java
│
├── service/
│   ├── BroadcastService.java
│   ├── CustomerService.java
│   ├── BroadcastProgressService.java
│   └── MessageProcessingService.java
│
├── worker/
│   └── BroadcastWorker.java
│
├── integration/
│   ├── MessagingGateway.java
│   └── MockMessagingGateway.java
│
├── repository/
│   ├── CustomerRepository.java
│   ├── BroadcastRepository.java
│   └── BroadcastRecipientRepository.java
│
├── entity/
│   ├── Customer.java
│   ├── Broadcast.java
│   └── BroadcastRecipient.java
│
├── dto/
│   ├── request/
│   │   └── CreateBroadcastRequest.java
│   └── response/
│       ├── BroadcastResponse.java
│       └── BroadcastProgressResponse.java
│
├── enums/
│   ├── BroadcastStatus.java
│   ├── MessageStatus.java
│   └── ChannelType.java
│
└── exception/
    ├── BusinessException.java
    └── GlobalExceptionHandler.java
```
File PrimeFaces:
```text
src/main/webapp/
│
├── broadcast.xhtml
│
└── WEB-INF/
    └── web.xml
```

## 4.2. Penjelasan setiap komponen
Component	Responsibility
BroadcastView	Mengelola state UI dan AJAX action
BroadcastController	Menangani permintaan dari UI
BroadcastService	Membuat dan menjalankan broadcast
BroadcastWorker	Menjalankan background processing
MockMessagingGateway	Simulasi WhatsApp API
BroadcastRepository	Menyimpan data broadcast
BroadcastProgressService	Menghitung progress
CustomerRepository	Mengambil customer

## 4.3. Memilih asynchronous processing model
Ada beberapa pendekatan yang bisa digunakan di Java.
Model	Kelebihan	Kekurangan
Thread	Sederhana	Sulit mengelola lifecycle
ExecutorService	Thread pool management	Harus mengelola lifecycle sendiri
CompletableFuture	Asynchronous composition	Harus menggunakan executor yang tepat
Jakarta ManagedExecutorService	Dikelola application server	Bergantung pada Jakarta EE
EJB @Asynchronous	Mudah digunakan dalam EJB	Lebih terikat pada EJB lifecycle

Recommended
 Jakarta ManagedExecutorService

Alasannya:
1. Application server mengelola thread.
2. Tidak perlu membuat raw thread.
3. Cocok dengan Jakarta EE.
4. Dapat dikombinasikan dengan CompletableFuture.
5. Lebih tepat untuk aplikasi enterprise yang berjalan di application server.

Contoh konfigurasi:
```text
import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.concurrent.ManagedExecutorService;

@ApplicationScoped
public class ExecutorConfig {

    @Resource(lookup = "java:comp/DefaultManagedExecutorService")
    private ManagedExecutorService executor;

    public ManagedExecutorService getExecutor() {
        return executor;
    }
}
```

Kemudian kita gunakan executor tersebut untuk memproses broadcast.
```text
@ApplicationScoped
public class BroadcastWorker {

    @Inject
    private MessageProcessingService processingService;

    @Inject
    private ExecutorConfig executorConfig;

    public void execute(UUID broadcastId) {

        executorConfig.getExecutor().submit(() -> {
            processingService.processBroadcast(broadcastId);
        });
    }
}
```

Contoh di atas menjalankan broadcast pada background thread. Worker tidak boleh mengakses komponen JSF secara langsung.

Penting: Jangan melakukan update terhadap @ViewScoped bean dari background thread. Ini berpotensi menyebabkan race condition dan masalah JSF lifecycle.

Solusinya:
- Worker memperbarui status di database.
- Frontend melakukan AJAX polling.
- Managed Bean membaca status terbaru dari database.
- PrimeFaces memperbarui komponen UI.
Dengan demikian, UI dan background worker tidak berbagi mutable state secara langsung.

## 4.4. Mock Integration Service
Kita membutuhkan simulasi API eksternal.

Business rule:
- Random delay 1–2 detik.
- Success rate 90%.
- Failure rate 10%.
Contoh implementasi:
```text
@ApplicationScoped
public class MockMessagingGateway {

    private final Random random = new Random();

    public boolean sendMessage(
            String phoneNumber,
            String message
    ) {

        try {
            int delay = 1000 + random.nextInt(1001);

            Thread.sleep(delay);

            // Simulate 10% failure
            return random.nextDouble() >= 0.10;

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Message processing interrupted", e
            );
        }
    }
}
```

Untuk prototype, ini sudah cukup menggambarkan external API yang lambat dan kadang gagal.

Dalam implementasi production, gateway sebaiknya mengembalikan typed result, bukan hanya boolean, agar bisa membedakan:
- Success.
- Temporary failure.
- Rate limit.
- Permanent failure.
- Timeout.
## 4.5. Message processing service
Tugas service ini adalah mengambil recipient yang masih pending, mengirim pesan, lalu menyimpan status.

Gambaran implementasi:
```
@ApplicationScoped
public class MessageProcessingService {

    @Inject
    private BroadcastRecipientRepository recipientRepository;

    @Inject
    private MockMessagingGateway messagingGateway;

    @Transactional
    public void processRecipient(UUID recipientId) {

        BroadcastRecipient recipient =
            recipientRepository.findById(recipientId);

        recipient.setStatus(MessageStatus.PROCESSING);

        // Persist processing state
    }

    public void sendRecipient(UUID recipientId) {

        // Load data in a transaction
        // Call external API outside the transaction
        // Update result in a new transaction
    }
}
```
Perhatikan bahwa kita tidak boleh mempertahankan transaksi database selama external API call berlangsung.

Desain yang benar:
1. Ambil recipient dan ubah status menjadi PROCESSING.
2. Commit transaction.
3. Panggil external API.
4. Mulai transaction baru.
5. Update status menjadi SENT atau FAILED.
6. Commit transaction.
Ini menghindari database connection tertahan selama 1–2 detik.

# 5. API Contract Design
Walaupun frontend menggunakan JSF dan PrimeFaces, kita tetap perlu mendefinisikan contract antara presentation layer dan business layer.

Untuk prototype ini, ada dua pendekatan:
- JSF Managed Bean memanggil application service secara langsung.
- Backend menyediakan REST API yang dapat digunakan oleh frontend atau sistem lain.
Saya merekomendasikan application service sebagai implementasi utama. REST API bisa ditambahkan sebagai extension, bukan kewajiban challenge.
## 5.1. API endpoint design
Berikut rancangan REST contract jika nantinya aplikasi diekspos melalui REST.
Method	Endpoint	Description
GET	/api/v1/customers	Mengambil customer
POST	/api/v1/broadcasts	Membuat broadcast
GET	/api/v1/broadcasts/{id}	Mengambil detail broadcast
GET	/api/v1/broadcasts/{id}/progress	Mengambil progress
GET	/api/v1/broadcasts/{id}/recipients	Mengambil status recipients
POST	/api/v1/broadcasts/{id}/retry	Retry pesan gagal

## 5.2. API – Get Customers
Request
GET /api/v1/customers?page=0&size=10

Response
```JSON
{
  "data": [
    {
      "id": "c101",
      "name": "John Doe",
      "phoneNumber": "+628123456789",
      "status": "ACTIVE"
    },
    {
      "id": "c102",
      "name": "Jane Smith",
      "phoneNumber": "+628123456780",
      "status": "ACTIVE"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 10
}
```

5.3. API – Create Broadcast
Request
POST /api/v1/broadcasts
Content-Type: application/json

Request body:
```JSON
{
  "name": "December Promotion",
  "channel": "WHATSAPP",
  "message": "Hello, we have a special promotion!",
  "customerIds": [
    "c101",
    "c102",
    "c103"
  ]
}
```
Response – HTTP 202 Accepted
```JSON
{
  "broadcastId": "b001",
  "status": "QUEUED",
  "totalRecipients": 3,
  "message": "Broadcast successfully queued"
}
```

Mengapa HTTP 202?

Karena server menerima permintaan dan menjadwalkan proses asynchronous, tetapi pengiriman pesan belum tentu selesai ketika response diberikan.
## 5.4. API – Get Broadcast Progress
Request
GET /api/v1/broadcasts/b001/progress
Response
```JSON
{
  "broadcastId": "b001",
  "status": "PROCESSING",
  "totalRecipients": 10,
  "processed": 6,
  "sent": 5,
  "failed": 1,
  "pending": 4,
  "progressPercentage": 60
}
```
Perhitungan:
\[
Progress = \frac{Processed}{TotalRecipients} \times 100
\]

Contoh:
\[
Progress = \frac{6}{10} \times 100 = 60\%
\]

## 5.5. API – Get Recipient Status
Request
GET /api/v1/broadcasts/b001/recipients

Response
```JSON
{
  "data": [
    {
      "customerName": "John Doe",
      "phoneNumber": "+628123456789",
      "status": "SENT"
    },
    {
      "customerName": "Jane Smith",
      "phoneNumber": "+628123456780",
      "status": "FAILED"
    }
  ]
}
```
## 5.6. API – Retry Failed Messages
Request
POST /api/v1/broadcasts/b001/retry
Response
```JSON
{
  "broadcastId": "b001",
  "status": "QUEUED",
  "retryCount": 1,
  "message": "Failed messages successfully queued for retry"
}
```
Untuk production, endpoint retry perlu mendukung idempotency agar pesan tidak terkirim dua kali akibat request berulang.

# 6. Database Design – PostgreSQL
Sekarang kita masuk ke database architecture.

Saya menyarankan menggunakan tiga tabel utama:
1. customers
2. broadcasts
3. broadcast_recipients
Relasi ini sudah cukup untuk menyelesaikan challenge.

## 6.1. Entity Relationship Diagram
## 6.2. Table: customers
Menyimpan data customer.
```SQL
CREATE EXTENSION IF NOT EXISTS pgcrypto;

CREATE TABLE broadcast_db.customers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150) NOT NULL,

    phone_number VARCHAR(20) NOT NULL UNIQUE,

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_customer_status
        CHECK (status IN ('ACTIVE', 'INACTIVE'))
);
```

Sample data:
```SQL
INSERT INTO broadcast_db.customers (name, phone_number)
VALUES
('John Doe', '+628123456789'),
('Jane Smith', '+628123456780'),
('Michael Brown', '+628123456781'),
('Sarah Wilson', '+628123456782'),
('David Johnson', '+628123456783'),
('Emily Davis', '+628123456784'),
('Robert Miller', '+628123456785'),
('Jessica Garcia', '+628123456786'),
('Daniel Martinez', '+628123456787'),
('Olivia Anderson', '+628123456788');
```

## 6.3. Table: broadcasts
Menyimpan informasi broadcast utama.
```SQL
CREATE TABLE broadcast_db.broadcasts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    name VARCHAR(150),

    channel VARCHAR(30) NOT NULL,

    message TEXT NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'QUEUED',

    total_recipients INTEGER NOT NULL DEFAULT 0,

    sent_count INTEGER NOT NULL DEFAULT 0,

    failed_count INTEGER NOT NULL DEFAULT 0,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    started_at TIMESTAMPTZ,

    completed_at TIMESTAMPTZ,

    CONSTRAINT chk_broadcast_channel
        CHECK (channel IN ('WHATSAPP', 'FACEBOOK')),

    CONSTRAINT chk_broadcast_status
        CHECK (status IN (
            'QUEUED',
            'PROCESSING',
            'COMPLETED',
            'COMPLETED_WITH_ERRORS',
            'FAILED'
        ))
);
```

## 6.4. Table: broadcast_recipients
Tabel ini merupakan bagian paling penting karena setiap customer memiliki status pengiriman masing-masing.
```SQL
CREATE TABLE broadcast_db.broadcast_recipients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    broadcast_id UUID NOT NULL,
    customer_id UUID NOT NULL,

    phone_number VARCHAR(20) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    retry_count INTEGER NOT NULL DEFAULT 0,

    error_message TEXT,

    sent_at TIMESTAMPTZ,

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    CONSTRAINT fk_recipient_broadcast
        FOREIGN KEY (broadcast_id)
        REFERENCES broadcast_db.broadcasts(id),

    CONSTRAINT fk_recipient_customer
        FOREIGN KEY (customer_id)
        REFERENCES broadcast_db.customers(id),

    CONSTRAINT uq_broadcast_customer
        UNIQUE (broadcast_id, customer_id),

    CONSTRAINT chk_recipient_status
        CHECK (
            status IN (
                'PENDING',
                'PROCESSING',
                'SENT',
                'FAILED'
            )
        )
);
```

## 6.5. Database indexing
Tambahkan index agar query progress dan recipient lebih efisien.
```SQL
CREATE INDEX idx_broadcast_status
ON broadcast_db.broadcasts(status);

CREATE INDEX idx_recipient_broadcast_status
ON broadcast_db.broadcast_recipients(broadcast_id, status);

CREATE INDEX idx_recipient_pending
ON broadcast_db.broadcast_recipients(broadcast_id, created_at)
WHERE status = 'PENDING';
```
## 6.6. Database relationship
Relationship	Cardinality
Customer → Broadcast Recipient	One-to-Many
Broadcast → Broadcast Recipient	One-to-Many
Broadcast → Customer	Many-to-Many melalui broadcast_recipients

Mengapa kita membutuhkan broadcast_recipients?

Karena satu broadcast dapat dikirim ke banyak customer, dan setiap customer memiliki status pengiriman yang berbeda.

Contoh:
| Customer	| Status |
|-----------|--------|
| John Doe	| SENT |
| Jane Smith |	FAILED |
| Michael Brown	| SENT |
| Sarah Wilson	| PENDING |
| David Johnson	| PROCESSING |

Tanpa tabel recipient, kita akan kesulitan melakukan tracking individual.

# 7. Frontend System Design – PrimeFaces
Sekarang kita desain single page sesuai requirement dokumen:

broadcast.xhtml

Tidak perlu membuat halaman terpisah.
## 7.1. UI layout
Saya menyarankan tampilan seperti berikut: ui template image

## 7.2. PrimeFaces component selection
| Component	| Usage |
|-----------|-------|
| p:dataTable |	Customer listing |
| p:column | Customer columns |
| p:selectBooleanCheckbox |	Customer selection |
| p:inputTextarea |	Broadcast message |
| p:commandButton |	Start broadcast |
| p:progressBar |	Progress indicator |
| p:poll |	Periodic status update |
| p:messages |	Validation and error feedback |

# 7.3. Frontend interaction flow 

# 7.4. Managed Bean
Kita gunakan @Named dan @ViewScoped.

Mengapa @ViewScoped?

Karena state yang kita kelola hanya berlaku selama user berada di halaman broadcast.

Contoh:
```Java
@Named
@ViewScoped
public class BroadcastView implements Serializable {

    @Inject
    private BroadcastController broadcastController;

    private List<Customer> customers;

    private List<UUID> selectedCustomerIds;

    private String message;

    private UUID broadcastId;

    private BroadcastProgressResponse progress;

    @PostConstruct
    public void init() {
        customers = broadcastController.getCustomers();
        selectedCustomerIds = new ArrayList<>();
    }

    public void startBroadcast() {

        if (selectedCustomerIds == null ||
            selectedCustomerIds.isEmpty()) {
            return;
        }

        broadcastId = broadcastController.startBroadcast(
            selectedCustomerIds,
            message
        );
    }

    public void refreshProgress() {

        if (broadcastId != null) {
            progress = broadcastController.getProgress(
                broadcastId
            );
        }
    }

    // Getters and setters
}
```

Catatan: DTO, entity, dan exception handling perlu disesuaikan dengan implementasi lengkap. Bean ini hanya menangani state dan interaksi halaman.
7.5. Single page – broadcast.xhtml
Berikut kerangka PrimeFaces yang akan kita implementasikan.
```xml
<html xmlns="http://www.w3.org/1999/xhtml"
      xmlns:h="jakarta.faces.html"
      xmlns:f="jakarta.faces.core"
      xmlns:p="primefaces">

<h:head>
    <title>Priority Broadcast</title>
</h:head>

<h:body>

<h:form id="broadcastForm">

    <p:messages id="messages"/>

    <h2>Omnichannel Broadcast Engine</h2>

    <p:inputTextarea
        value="#{broadcastView.message}"
        placeholder="Enter broadcast message"
        rows="4"/>

    <p:dataTable
        id="customerTable"
        value="#{broadcastView.customers}"
        var="customer"
        rowKey="#{customer.id}">

        <p:column>
            <p:selectBooleanCheckbox
                value="#{customer.selected}"/>
        </p:column>

        <p:column headerText="Name">
            #{customer.name}
        </p:column>

        <p:column headerText="Phone">
            #{customer.phoneNumber}
        </p:column>

        <p:column headerText="Status">
            #{customer.status}
        </p:column>

    </p:dataTable>

    <p:commandButton
        value="Start Priority Broadcast"
        action="#{broadcastView.startBroadcast}"
        process="@form"
        update="messages customerTable progressPanel"
        onstart="PF('progressPoll').start();"
        icon="pi pi-send"/>

    <p:outputPanel id="progressPanel">

        <p:progressBar
            value="#{broadcastView.progress.progressPercentage}"
            labelTemplate="{value}%"/>

    </p:outputPanel>

    <p:poll
        widgetVar="progressPoll"
        interval="2"
        autoStart="false"
        listener="#{broadcastView.refreshProgress}"
        update="progressPanel customerTable messages"/>

</h:form>

</h:body>
</html>
```

Ada beberapa hal penting yang harus kita perbaiki ketika masuk implementasi:
- Selection harus benar-benar disimpan dalam model yang konsisten dan tidak sekadar mengandalkan properti selected yang belum didefinisikan.
- Polling harus dihentikan ketika broadcast selesai.
- Progress harus aman ketika belum ada broadcast.
- Tombol start harus dinonaktifkan ketika job sedang berjalan.
- Jangan mengirim customer yang tidak ACTIVE.
p:poll adalah pilihan yang sederhana untuk challenge ini. Kita tidak membutuhkan WebSocket untuk 10 recipients.

# 8. Broadcast Status Management
Kita perlu mendefinisikan status lifecycle secara jelas.
## 8.1. Recipient status
Message lifecycle
1. PENDING
   Pesan sudah tersimpan tetapi belum diproses.
2. PROCESSING
   Background worker sedang mengirim pesan.
3. SENT
   Mock API mengembalikan hasil sukses.
4. FAILED
   Pengiriman mengalami kegagalan.

## 8.2. Broadcast status
Broadcast memiliki lifecycle tersendiri:
```text
QUEUED
   |
   v
PROCESSING
   |
   +------> COMPLETED
   |
   +------> COMPLETED_WITH_ERRORS
   |
   +------> FAILED
```

Perbedaannya:
- COMPLETED: Semua recipient berhasil dikirim.
- COMPLETED_WITH_ERRORS: Seluruh recipient sudah diproses, tetapi terdapat kegagalan.
- FAILED: Broadcast tidak dapat diselesaikan karena kegagalan proses secara keseluruhan.
Contoh:
Total	Sent	Failed	Broadcast status
10	10	0	COMPLETED
10	9	1	COMPLETED_WITH_ERRORS
10	7	3	COMPLETED_WITH_ERRORS

Status broadcast sebaiknya dihitung berdasarkan status recipient, bukan hanya berdasarkan jumlah task yang sudah dieksekusi.

# 9. Scalability Design – 50,000 Recipients
Ini merupakan salah satu pertanyaan terpenting dalam technical challenge.

Pertanyaannya:
If this broadcast had 50,000 recipients instead of 10, what changes would you make to your current implementation to ensure system stability?

Kita harus bisa menjelaskan perubahan arsitektur dari prototype menuju production.
## 9.1. Masalah jika menggunakan implementasi sederhana
Misalnya:
```Java
for (Customer customer : customers) {
    messagingGateway.sendMessage(
        customer.getPhoneNumber(),
        message
    );
}
```

Jika satu pesan membutuhkan rata-rata 1,5 detik:
\[
50.000 \times 1,5 = 75.000 \text{ detik}
\]

20,8 jam
Itu jika dikirim secara sequential.

Jika kita membuat 50.000 thread sekaligus, justru dapat menyebabkan:
- Memory exhaustion.
- Thread contention.
- Database connection exhaustion.
- External API overload.
- Application server instability.

## 9.2. Solusi architecture
Untuk 50.000 recipients, saya akan mengembangkan sistem menjadi:

## 9.3. Strategi scalability
Area	Prototype	Production
Processing	ManagedExecutorService	Distributed consumers
Queue	Database-backed tasks	RabbitMQ / Kafka
Concurrency	Bounded thread pool	Configurable consumers
Persistence	PostgreSQL	PostgreSQL
Retry	Manual retry	Retry policy + backoff
Rate limiting	Simulasi	Token bucket
Monitoring	AJAX polling	Metrics + observability
Delivery tracking	Recipient table	Delivery events

A. Batch processing
Jangan mengambil seluruh 50.000 recipient sekaligus.

Gunakan batch:
int batchSize = 500;

Worker mengambil 500 recipient setiap batch.

B. Bounded concurrency
Gunakan batas concurrent processing.

Contoh konfigurasi konseptual:
Maximum concurrent workers = 10
Maximum batch size         = 500
Maximum retry attempts     = 3

Angka tersebut merupakan contoh konfigurasi awal, bukan nilai universal. Harus disesuaikan dengan kapasitas server dan batas provider API.
C. Message queue
Gunakan RabbitMQ jika membutuhkan message delivery queue yang sederhana.

Gunakan Apache Kafka jika sistem membutuhkan event streaming dengan throughput tinggi dan banyak consumer.

Untuk broadcast engine, RabbitMQ dapat menjadi pilihan awal yang lebih sederhana.

D. Database optimization
- Pagination.
- Batch insert.
- Proper indexing.
- Connection pooling.
- Database transaction optimization.
- Avoid long-running transactions.
- Partitioning jika volume data historis berkembang besar.

# 10. Resilience Design – Rate Limit Handling
Pertanyaan ketiga challenge:
How would you handle a "Rate Limit" error from the external API to ensure no messages are lost?

Misalnya WhatsApp API mengembalikan:
HTTP/1.1 429 Too Many Requests

Artinya aplikasi mengirimkan request terlalu cepat atau telah mencapai batas yang ditentukan provider.

Kita tidak boleh langsung menganggap pesan tersebut gagal permanen.

## 10.1. Recommended solution
Gunakan:
1. Retry mechanism.
2. Exponential backoff.
3. Respect Retry-After header.
4. Persistent message status.
5. Dead Letter Queue untuk pesan yang gagal setelah batas retry.
6. Idempotency untuk mencegah duplicate delivery.

## 10.2. Exponential backoff
Contoh retry schedule:
Attempt	Delay
First retry	2 seconds
Second retry	4 seconds
Third retry	8 seconds
Fourth retry	16 seconds

Formula:
\[
Delay = \min(MaxDelay, BaseDelay \times 2^n)
\]

Tambahkan jitter agar banyak worker tidak retry pada waktu yang sama.

Jika provider mengirim Retry-After, prioritaskan nilai tersebut.

## 10.3. Retry workflow
## 10.4. Idempotency
Ada satu masalah yang sering terjadi pada sistem messaging.

Misalnya:
1. Aplikasi mengirim pesan.
2. External API berhasil menerima pesan.
3. Response API mengalami timeout.
4. Aplikasi menganggap pengiriman gagal.
5. Aplikasi melakukan retry.
6. Customer menerima pesan dua kali.
Untuk mengurangi risiko ini, kita membutuhkan idempotency key yang konsisten untuk setiap logical message.

Contoh:
broadcastId + recipientId

Kirim key yang sama pada setiap retry jika provider mendukung idempotency.

Perlu diingat bahwa idempotency lokal saja tidak menjamin exactly-once delivery. Kita membutuhkan dukungan idempotency dari provider atau mekanisme rekonsiliasi status.

# 11. Langkah-Langkah Memulai Project
Sekarang kita masuk ke implementasi.

Saya menyarankan jangan langsung membuat semua class. Bangun project secara bertahap dan pastikan setiap layer berjalan sebelum melanjutkan.
## 11.1. Development environment
Pastikan sudah tersedia:
Software	Version
JDK	21
Maven	3.9+
PostgreSQL	16+
Wildfly Server	6.x
PrimeFaces	Versi kompatibel Jakarta EE 10
IntelliJ IDEA	Community / Ultimate
Docker	Versi terbaru yang stabil

## 11.2. Create Maven project
Nama project:
omnichannel-broadcast-engine


Pilih Maven WAR project.
```text
omnichannel-broadcast-engine/
│
├── pom.xml
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │
│   │   ├── resources/
│   │   │   └── META-INF/
│   │   │       └── persistence.xml
│   │   │
│   │   └── webapp/
│   │       ├── broadcast.xhtml
│   │       └── WEB-INF/
│   │           └── web.xml
│   │
│   └── test/
│       └── java/
│
└── README.md
```

11.3. Maven dependencies
Contoh pom.xml untuk baseline Jakarta EE 10:
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="
         http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <modelVersion>4.0.0</modelVersion>

    <groupId>com.omnichannel</groupId>
    <artifactId>broadcast-engine</artifactId>
    <version>1.0.0</version>

    <packaging>war</packaging>

    <properties>
        <maven.compiler.release>21</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <jakartaee.version>10.0.0</jakartaee.version>
    </properties>

    <dependencies>

        <dependency>
            <groupId>jakarta.platform</groupId>
            <artifactId>jakarta.jakartaee-api</artifactId>
            <version>${jakartaee.version}</version>
            <scope>provided</scope>
        </dependency>

        <dependency>
            <groupId>org.primefaces</groupId>
            <artifactId>primefaces</artifactId>
            <version>14.0.0</version>
            <classifier>jakarta</classifier>
        </dependency>

        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <version>42.7.7</version>
        </dependency>

    </dependencies>

    <build>
        <finalName>broadcast-engine</finalName>
    </build>

</project>
```

Catatan: Versi di atas merupakan baseline contoh untuk memulai, bukan klaim versi terbaru. Pastikan versi PrimeFaces, JDBC driver, dan Wildfly yang dipilih sudah diuji kompatibilitasnya sebelum deployment.

## 11.4. Docker PostgreSQL
Buat file docker-compose.yml.
```yml
services:

  postgres:
    image: postgres:16

    container_name: broadcast-postgres

    environment:
      POSTGRES_DB: broadcast_db
      POSTGRES_USER: broadcast_user
      POSTGRES_PASSWORD: broadcast_password

    ports:
      - "5432:5432"

    volumes:
      - postgres_data:/var/lib/postgresql/data

    healthcheck:
      test:
        - CMD-SHELL
        - pg_isready -U broadcast_user -d broadcast_db
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  postgres_data:
```
Jalankan:
```cmd
docker compose up -d
```
Cek:
```cmd
docker ps
```
11.5. Database connection
Buat persistence.xml.
```xml
<?xml version="1.0" encoding="UTF-8"?>

<persistence
    xmlns="https://jakarta.ee/xml/ns/persistence"
    version="3.1">

    <persistence-unit name="broadcastPU">

        <jta-data-source>
            java:app/jdbc/BroadcastDS
        </jta-data-source>

        <properties>

            <property
                name="jakarta.persistence.schema-generation.database.action"
                value="none"/>

        </properties>

    </persistence-unit>

</persistence>
```
Untuk konfigurasi ini, kita perlu membuat JDBC connection pool dan JTA datasource BroadcastDS di Payara/Wildfly terlebih dahulu.

# 12. Implementation Roadmap
Berikut urutan implementasi yang saya rekomendasikan.
Project development checklist
Target pengerjaan challenge: 3–5 jam fokus, sesuai dokumen asli. Bisa diperpanjang jika ingin menyempurnakan production-oriented features.
Overall progress
0/33

Phase 1 – Project Setup
- [ ] Create Maven WAR project
- [ ] Configure Java 21 and Jakarta EE
- [ ] Configure PrimeFaces
- [ ] Run PostgreSQL using Docker
- [ ] Configure Payara datasource


Phase 2 – Database
- [ ] Create customers table
- [ ] Create broadcasts table
- [ ] Create broadcast_recipients table
- [ ] Insert 10 mock customers
- [ ] Create JPA entities and repositories


Phase 3 – Backend
- [ ] Implement CustomerService
- [ ] Implement MockMessagingGateway
- [ ] Implement BroadcastWorker
- [ ] Implement asynchronous processing
- [ ] Implement progress calculation


Phase 4 – Frontend
- [ ] Create broadcast.xhtml
- [ ] Implement customer selection
- [ ] Implement message input
- [ ] Implement Start Priority Broadcast AJAX
- [ ] Implement p:progressBar
- [ ] Implement p:poll


Phase 5 – Testing
- [ ] Test customer selection
- [ ] Test AJAX without page refresh
- [ ] Test background processing
- [ ] Verify 1–2 second API delay
- [ ] Verify 10% failure simulation
- [ ] Verify progress and final status


Phase 6 – Submission
- [ ] Write architecture explanation
- [ ] Answer scalability question
- [ ] Answer rate-limit question
- [ ] Write README.md
- [ ] Push project to GitHub

# 13. Testing Strategy
Jangan hanya menguji apakah pesan berhasil dikirim. Kita juga perlu menguji behavior sistem.
Test case	Expected result
Select 3 customers	Hanya 3 customer diproses
No customer selected	Validation error
Empty message	Validation error
Start broadcast	AJAX tanpa full refresh
External API success	Status SENT
External API failure	Status FAILED
Random delay	1–2 detik
Multiple recipients	Background processing
UI polling	Progress berubah
All messages processed	Broadcast completed
Application interruption	Status tidak boleh diam-diam kehilangan pesan

Untuk challenge, pastikan juga melakukan integration test menggunakan database PostgreSQL, bukan hanya H2.

## 13.1. Contoh expected result
Misalnya user memilih 10 customers.
Broadcast result
Completed with errors
100%
9
Successfully sent
1
Failed
10
Total recipients

# 14. Architecture Decisions – Jawaban untuk Technical Challenge
Bagian ini penting karena evaluator tidak hanya melihat source code, tetapi juga kemampuan menjelaskan keputusan engineering.

Berikut contoh jawaban dalam bahasa Inggris yang bisa dimasukkan ke ARCHITECTURE.md.

# 15. Rekomendasi Final Architecture
Untuk technical challenge ini, jangan langsung membangun sistem production yang terlalu kompleks.

Gunakan dua tahap desain:
Component	Challenge prototype	Future production
Architecture	Modular Monolith	Modular services
Backend	Java 21 Jakarta EE	Java 21+
Frontend	PrimeFaces single page	PrimeFaces / modern frontend
Async	ManagedExecutorService	RabbitMQ consumers
Database	PostgreSQL	PostgreSQL
Progress	AJAX polling	Polling / WebSocket
Retry	Basic failure handling	Exponential backoff
Integration	Mock API	WhatsApp / Facebook API

Keputusan utama saya: bangun prototype menggunakan Modular Monolith, Jakarta ManagedExecutorService, PostgreSQL sebagai persistent state, dan PrimeFaces AJAX polling.

Ini memenuhi kebutuhan challenge tanpa overengineering, tetapi tetap menunjukkan pemahaman terhadap scalability dan reliability.

Build WAR menggunakan Maven
Buka CMD pada root project:
```text
cd /d C:\Users\joko_\Documents\omnichannel-broadcast-engine
```
Build:
```cmd
mvn clean package -DskipTests
```
Target hasil:
```text
BUILD SUCCESS
```

Periksa file WAR:
```text
dir target\omnichannel-broadcast-engine.war
```

# Pengujian datasource WildFly 41
2.1. Pastikan PostgreSQL Docker berjalan
Buka PowerShell:
```PS
cd C:\Users\joko_\Documents\omnichannel-broadcast-engine
```
```PS
docker ps
```
Pastikan container omnichannel-postgres berstatus Up.
Periksa port:
```PS
docker port omnichannel-postgres
```
Seharusnya terdapat mapping:
```TEXT
5432/tcp -> 0.0.0.0:5432
```

Pastikan WildFly berjalan
Buka terminal PowerShell baru.
Jalankan:
```PS/CMD
cd C:\tools\wildfly-ee-10-41.0.0.Final\bin
```

Jika WildFly belum berjalan, buka terminal baru dan jalankan:
```PS/CMD
.\standalone.bat -c standalone.xml -Djboss.http.port=8083
```

Tunggu sampai muncul pesan:
WFLYSRV0010: Deployed ...

atau pesan bahwa server sudah mencapai status started.
# 2.3. Masuk ke WildFly CLI
Di terminal PowerShell lainnya:
```PS/CMD
cd C:\tools\wildfly-ee-10-41.0.0.Final\bin
```
Jalankan:
```CMD
.\jboss-cli.bat --connect --controller=localhost:9990
```

Jika berhasil, prompt akan berubah menjadi:
```TEXT
[standalone@localhost:9990 /]
```
2.4. Periksa konfigurasi datasource
Jalankan:
```CLI WILDFLY
/subsystem=datasources/data-source=broadcastDS:read-resource(include-runtime=true,recursive=true)
```

Pastikan konfigurasi menunjukkan:
| Properti |	Nilai yang diharapkan |
|----------| -------------------------|
| JNDI Name | 	java:/jdbc/broadcastDS |
| Driver |	postgresql |
| Connection URL |	jdbc:postgresql://localhost:5432/postgresql?schema=broadcast_db |
| Username	postgres |
| Enabled |	true |

Jangan kirimkan password database jika muncul dalam output.

2.5. Test koneksi datasource
Ini merupakan pengujian paling penting.

Jalankan:
```cli wildfly
/subsystem=datasources/data-source=broadcastDS:test-connection-in-pool
```

Hasil yang kita harapkan
```text
Success
{
    "outcome" => "success",
    "result" => [true]
}
```
Artinya WildFly berhasil membuat koneksi ke PostgreSQL menggunakan datasource broadcastDS.

Jika hasilnya failed, jangan mengubah konfigurasi dulu. Kirimkan pesan error lengkapnya.

Langkah 3. Verifikasi JNDI datasource
Setelah koneksi berhasil, periksa apakah datasource sudah terdaftar:
```cli wildfly
/subsystem=naming:jndi-view
```

Cari:
```text
java:/jdbc/broadcastDS
```
Nama JNDI ini harus sama dengan konfigurasi di Java:
DatabaseConnectionBean.java
```java
@Resource(lookup = "java:/jdbc/broadcastDS")
private DataSource dataSource;
```

persistence.xml
```xml
<jta-data-source>java:/jdbc/broadcastDS</jta-data-source>
```
Keduanya harus konsisten.
