# TÀI LIỆU PHÂN TÍCH VÀ BẢO VỆ ĐỒ ÁN: CONSISTENT HASHING VISUALIZER

> **Dự án**: Consistent Hashing Visualizer  
> **Ngôn ngữ**: Kotlin  
> **Giao diện**: Jetpack Compose (Material Design 3)  
> **Kiến trúc**: MVVM (Model - View - ViewModel) + Repository Pattern  

---

## MỤC LỤC

1. [Phần 1. Tổng Quan Kiến Trúc Dự Án](#phần-1-tổng-quan-kiến-trúc-dự-án)
2. [Phần 2. Phân Tích Chi Tiết Từng File Source Code](#phần-2-phân-tích-chi-tiết-từng-file-source-code)
3. [Phần 3. Giải Thích Toàn Bộ Các Hàm Và Phương Thức](#phần-3-giải-thích-toàn-bộ-các-hàm-và-phương-thức)
4. [Phần 4. Giải Thích Chuyên Sâu Hai Thuật Toán Băm](#phần-4-giải-thích-chuyên-sâu-hai-thuật-toán-băm)
5. [Phần 5. Luồng Dữ Liệu Toàn Ứng Dụng (Data Flow & Sequence Diagrams)](#phần-5-luồng-dữ-liệu-toàn-ứng-dụng-data-flow--sequence-diagrams)
6. [Phần 6. Phân Tích Chi Tiết 8 Màn Hình Giao Diện](#phần-6-phân-tích-chi-tiết-8-màn-hình-giao-diện)
7. [Phần 7. Tổng Hợp Kiến Thức Kotlin & Jetpack Compose Trong Dự Án](#phần-7-tổng-hợp-kiến-thức-kotlin--jetpack-compose-trong-dự-án)
8. [Phần 8. Bộ Câu Hỏi & Câu Trả Lời Bảo Vệ Đồ Án (10 Nhóm)](#phần-8-bộ-câu-hỏi--câu-trả-lời-bảo-vệ-đồ-án-10-nhóm)
9. [Phần 9. Những Điểm Cần Cảnh Báo & Lưu Ý Kiến Trúc](#phần-9-những-điểm-cần-cảnh-báo--lưu-ý-kiến-trúc)
10. [Phần 10. Tổng Kết](#phần-10-tổng-kết)

---

## PHẦN 1. TỔNG QUAN KIẾN TRÚC DỰ ÁN

### 1. Cấu trúc thư mục và phân chia Package
Dự án được tổ chức chuẩn hóa theo kiến trúc Android hiện đại trong package root `com.example.consistenthashing`:

```text
com.example.consistenthashing
├── algorithm/           # Tầng thuật toán thuần (Pure Kotlin Algorithm Domain)
│   ├── HashFunction.kt  # Hàm băm FNV-1a 32-bit
│   ├── TraditionalHashing.kt # Thuật toán Traditional Modulo Hashing
│   └── ConsistentHashing.kt  # Thuật toán Consistent Hashing & Hash Ring
├── data/                # Tầng quản lý dữ liệu (Data & Repository Layer)
│   └── HashingRepository.kt  # Nguồn dữ liệu chung, đồng bộ snapshot 2 thuật toán
├── ui/                  # Tầng giao diện người dùng (Presentation Layer)
│   ├── components/      # Các UI component tái sử dụng (Canvas, Dialogs, Pickers, BottomNav, Header)
│   ├── model/           # Data models phục vụ hiển thị UI (ServerInfo, KeyInfo, MockData)
│   ├── navigation/      # Quản lý tuyến đường điều hướng (Screen.kt, AppNavigation.kt)
│   ├── screen/          # 8 màn hình chức năng của ứng dụng
│   ├── theme/           # Định nghĩa màu sắc, font chữ và Theme Material 3
│   └── viewmodel/       # ViewModel quản lý state và xử lý tương tác người dùng
└── MainActivity.kt      # Activity chính duy nhất (Single-Activity Architecture)
```

### 2. Sơ đồ kiến trúc tổng quan (Mermaid)

```mermaid
graph TD
    UI_Screen[UI Screens - 8 Màn hình Composable] -->|Quan sát StateFlow| ViewModel[HashingViewModel]
    UI_Screen -->|Gửi Callback Tương Tác| ViewModel
    ViewModel -->|Gọi Hàm Nghiệp Vụ| Repository[HashingRepository]
    Repository -->|Tạo & Quản lý| Algo_Trad[TraditionalHashing]
    Repository -->|Tạo & Quản lý| Algo_Cons[ConsistentHashing]
    Algo_Trad -->|Băm ID bằng| HashFunc[HashFunction FNV-1a]
    Algo_Cons -->|Băm ID & Node bằng| HashFunc
    Repository -->|Phát Snapshot mới| ViewModel
    ViewModel -->|Cập nhật HashingUiState| UI_Screen
```

### 3. Giải thích Mô hình MVVM (Model - View - ViewModel) + Repository Pattern
- **View (UI Screens & Components)**: Các hàm Composable khai báo giao diện thuần túy (`HomeScreen`, `TraditionalHashingScreen`, `KeyLookupScreen`,...). UI **không bao giờ** tự tính toán phân phối hash hay lưu trữ state nghiệp vụ dài hạn. UI chỉ quan sát `HashingUiState` thông qua `StateFlow` (`collectAsStateWithLifecycle()`) và gửi sự kiện lên ViewModel khi người dùng tương tác.
- **ViewModel (`HashingViewModel`)**: Giữ trạng thái UI (`StateFlow<HashingUiState>`), làm cầu nối giữa giao diện và dữ liệu. Khi có sự kiện từ UI (thêm/xóa server, thêm/xóa key, đổi VN), ViewModel gọi Repository và cập nhật `StateFlow` để tất cả màn hình quan sát tự động vẽ lại.
- **Repository (`HashingRepository`)**: Quản lý **một tập dữ liệu đầu vào dùng chung duy nhất** (danh sách server và key) cho cả hai thuật toán. Đảm bảo tính nhất quán dữ liệu 100% giữa Traditional và Consistent Hashing.
- **Algorithm (`HashFunction`, `TraditionalHashing`, `ConsistentHashing`)**: Tầng thuật toán thuần (Pure Kotlin, không phụ thuộc vào Android SDK), chứa toàn bộ công thức toán học và logic phân phối key.

### 4. Lý do tách biệt các tầng (Separation of Concerns)
Nếu gộp tất cả code vào một file hoặc Composable:
1. **Lỗi đồng bộ dữ liệu**: Traditional và Consistent sẽ bị sai lệch danh sách Server/Key.
2. **Khó bảo trì và mở rộng**: Khi muốn sửa giao diện hoặc sửa thuật toán, ta sẽ làm hỏng phần còn lại.
3. **Không thể viết Unit Test**: Code UI đan xen logic thuật toán làm cho việc kiểm thử tự động bằng JUnit 4 trở nên bất khả thi.

---

## PHẦN 2. PHÂN TÍCH CHI TIẾT TỪNG FILE SOURCE CODE

### 1. Nhóm Algorithm
#### `HashFunction.kt`
- **Mục đích**: Cung cấp hàm băm **FNV-1a (Fowler-Noll-Vo) 32-bit** nhất quán cho toàn bộ ứng dụng.
- **Tầm quan trọng**: Là trái tim toán học của cả 2 thuật toán. Đảm bảo cùng một chuỗi ID luôn sinh ra cùng một giá trị băm $Long$ không dấu ($0 \le hash \le 2^{32}-1$).
- **Phụ thuộc**: `java.nio.charset.StandardCharsets`.
- **Nơi sử dụng**: `TraditionalHashing`, `ConsistentHashing`, `HashingRepository`, `KeyLookupScreen`.
- **Nếu xóa file này**: Ứng dụng không thể băm ID, toàn bộ 2 thuật toán và vòng băm bị ngưng hoạt động.

#### `TraditionalHashing.kt`
- **Mục đích**: Thực thi thuật toán băm truyền thống phân phối theo phép chia lấy dư (Modulo $N$).
- **Tầm quan trọng**: Minh họa trực quan nhược điểm của Modulo Hashing khi $N$ (số server) thay đổi.
- **Phụ thuộc**: `HashFunction.kt`.
- **Nơi sử dụng**: `HashingRepository.kt`.
- **Nếu xóa file này**: Màn hình `TraditionalHashingScreen` và phần so sánh Modulo sẽ bị lỗi.

#### `ConsistentHashing.kt`
- **Mục đích**: Thực thi thuật toán Consistent Hashing với Hash Ring và Virtual Nodes ($1..20$).
- **Tầm quan trọng**: Cốt lõi của đồ án, minh họa ưu điểm chỉ chuyển một lượng nhỏ key khi thay đổi server.
- **Phụ thuộc**: `HashFunction.kt`, `java.util.TreeMap`.
- **Nơi sử dụng**: `HashingRepository.kt`.
- **Nếu xóa file này**: Màn hình `ConsistentHashingScreen`, `VirtualNodesScreen` và Hash Ring bị hỏng.

---

### 2. Nhóm Data & ViewModel
#### `HashingRepository.kt`
- **Mục đích**: Nguồn dữ liệu trung tâm quản lý danh sách `servers` và `keys`, duy trì bộ đếm ID độc lập `S001`.., `K001`.., và sinh ra `HashingSnapshot`.
- **Tầm quan trọng**: Đảm bảo cả 2 thuật toán luôn chạy trên cùng dữ liệu đầu vào. Giữ lịch sử Rehashing trước/sau.
- **Phụ thuộc**: `TraditionalHashing`, `ConsistentHashing`, `HashFunction`, `Models.kt`.
- **Nơi sử dụng**: `HashingViewModel.kt`.

#### `HashingViewModel.kt`
- **Mục đích**: Quản lý `StateFlow<HashingUiState>`, xử lý thông điệp thông báo và xử lý tương tác UI.
- **Tầm quan trọng**: Giúp dữ liệu sống sót qua các lần Recomposition và xoay màn hình, cung cấp dữ liệu cho `AppNavigation`.
- **Phụ thuộc**: `HashingRepository.kt`, `androidx.lifecycle.ViewModel`.
- **Nơi sử dụng**: `AppNavigation.kt`.

---

### 3. Nhóm Navigation & Models & Components
#### `Screen.kt` & `AppNavigation.kt`
- **Mục đích**: Định nghĩa 8 tuyến đường điều hướng (`Screen.Home`, `Screen.Traditional`,...) và cài đặt `NavHost` trong Jetpack Compose.
- **Nơi sử dụng**: `MainActivity.kt`.

#### `Models.kt`
- **Mục đích**: Định nghĩa `ServerInfo`, `KeyInfo` và dữ liệu khởi tạo `MockData`.

#### `HashRingCanvas.kt`
- **Mục đích**: Vè đồ họa vòng băm Hash Ring bằng Jetpack Compose `Canvas`, hỗ trợ vẽ Server, Virtual Node, Key và đường đi Clockwise Walk.

#### `QuantityActionDialog.kt`
- **Mục đích**: Form dùng chung cho thao tác Thêm/Xóa Server và Key. Cho phép nhập tên tùy chỉnh khi thêm và xem trước danh sách phần tử bị xóa.

#### `DeleteServerDialog.kt`
- **Mục đích**: Hộp thoại cảnh báo khi xóa một Server cụ thể và thống kê số key sẽ bị phân phối lại.

---

## PHẦN 3. GIẢI THÍCH TOÀN BỘ CÁC HÀM VÀ PHƯƠNG THỨC

### 1. Class `HashFunction`
#### Hàm: `hash(input: String): Long`
- **Mục đích**: Băm chuỗi `input` (ID key hoặc ID server/node) thành số nguyên không dấu 32-bit (`Long`).
- **Tham số**: `input: String` (Chuỗi ID cần băm, ví dụ `"K001"`, `"S001#1"`).
- **Trả về**: `Long` (Giá trị hash từ $0$ đến $4.294.967.295$).
- **Logic thực thi**:
  1. Khởi tạo `hash = OFFSET_BASIS` ($2166136261L$).
  2. Chuyển chuỗi `input` thành mảng byte UTF-8.
  3. Lặp qua từng byte, lấy `unsignedByte = byte.toInt() and 0xFF`.
  4. Thực hiện `hash = hash xor unsignedByte.toLong()`.
  5. Nhân với `FNV_PRIME` ($16777619L$) và ép về 32-bit bằng `and UINT32_MASK` ($0xFFFFFFFFL$).
- **Ví dụ**: `hash("K001")` $\to$ `123456789L`.
- **Câu hỏi bảo vệ**: 
  - *Q: Tại sao phải dùng `and 0xFF`?* 
  - *A: Vì byte trong Java/Kotlin có dấu ($-128..127$), phép `and 0xFF` chuyển byte về số không dấu ($0..255$) trước khi băm.*

#### Hàm: `toRingPercent(hashValue: Long): Int`
- **Mục đích**: Quy đổi giá trị băm 32-bit không dấu sang thang tỉ lệ $0..99$ để vẽ vị trí trên vòng tròn Canvas.
- **Công thức**: `((hashValue & 0xFFFFFFFFL) * 100L) / (1L shl 32)`.

---

### 2. Class `TraditionalHashing`
#### Hàm: `assign(key: HashKey): KeyAssignment`
- **Mục đích**: Gán một Key vào Server theo phép chia lấy dư Modulo $N$.
- **Logic**: 
  ```kotlin
  val hashValue = HashFunction.hash(key.id)
  val serverIndex = (hashValue % servers.size).toInt()
  val server = servers[serverIndex]
  ```
- **Lưu ý quan trọng**: Băm `key.id` (ví dụ `"K001"`), tuyệt đối không băm tên/giá trị `key.value`.

---

### 3. Class `ConsistentHashing`
#### Hàm: `rebuildHashRing()`
- **Mục đích**: Xây dựng lại `TreeMap<Long, MutableList<RingNode>>` chứa tất cả Server và Virtual Nodes.
- **Logic**:
  1. Xóa `hashRing.clear()`.
  2. Với mỗi Server, lặp qua `virtualNodesPerServer` lần.
  3. Tạo `nodeName = if (isVirtual) "$serverId#${index+1}" else serverId`.
  4. Băm `position = HashFunction.hash(nodeName)`.
  5. Đưa `RingNode` vào `TreeMap`. Nếu trùng vị trí hash (Collision), thêm vào danh sách và sắp xếp theo ID server.

#### Hàm: `findClockwiseNode(keyHash: Long): RingNode?`
- **Mục đích**: Tìm node đầu tiên có vị trí băm $\ge keyHash$ theo chiều kim đồng hồ.
- **Logic**:
  ```kotlin
  val entry = hashRing.ceilingEntry(keyHash)
  val nodes = entry?.value ?: hashRing.firstEntry()?.value
  return nodes?.firstOrNull()
  ```
  - `ceilingEntry(keyHash)`: Tìm node có hash lớn hơn hoặc bằng `keyHash`.
  - Nếu `entry == null` (vượt quá node cuối cùng trên vòng): Quay vòng (`wrap-around`) về `hashRing.firstEntry()`.

---

### 4. Class `HashingRepository`
#### Hàm: `generateServerId(): String` & `generateKeyId(): String`
- **Mục đích**: Sinh ID tự động duy nhất `S001`, `S002`.. và `K001`, `K002`..
- **Logic**: Duy trì `serverCounter` và `keyCounter` tăng dần. Khi xóa một Server hay Key, bộ đếm **không giảm**, đảm bảo ID cũ đã xóa không bao giờ bị tái sử dụng hay trùng lặp.

---

## PHẦN 4. GIẢI THÍCH CHUYÊN SÂU HAI THUẬT TOÁN BĂM

### A. Traditional Hashing (Modulo Hashing)
1. **Nguyên lý**: Sử dụng phép toán chia lấy dư Modulo $N$ ($N$ là tổng số server hiện tại).
2. **Công thức**: $\text{serverIndex} = \text{hash}(\text{key.id}) \pmod N$.
3. **Nhược điểm lớn**: Khi $N$ thay đổi (thêm hoặc xóa 1 server), toàn bộ phép modulo của hầu hết các key đều đổi kết quả. Điều này dẫn đến tỷ lệ Rehashing rất cao ($\approx \frac{N-1}{N}$ hay $75-90\%$ số key phải chuyển server), gây bão lưu lượng (Cache Stampede) trong hệ thống thực tế.

#### Ví dụ mô phỏng Traditional Hashing:
- Giả sử có $N = 4$ Server: `S001` (idx 0), `S002` (idx 1), `S003` (idx 2), `S004` (idx 3).
- Giả sử `hash("K001") = 12`. Khi $N=4 \to 12 \pmod 4 = 0 \to$ `S001`.
- Thêm 1 server mới ($N = 5$): Phép chia thành $12 \pmod 5 = 2 \to$ `S003`. Key `K001` buộc phải chuyển từ `S001` sang `S003`!

---

### B. Consistent Hashing (Hash Ring & Virtual Nodes)
1. **Nguyên lý**: Cả Server và Key đều được băm lên cùng một dải không gian băm vòng tròn (Hash Ring từ $0$ đến $2^{32}-1$).
2. **Quy tắc phân phối**: Muốn biết Key $K$ thuộc Server nào, từ vị trí $K$ trên vòng băm, di chuyển **theo chiều kim đồng hồ** đến khi gặp Server/Virtual Node đầu tiên.
3. **Ưu điểm vượt trội**: Khi thêm hoặc xóa 1 Server, chỉ có các key nằm trong đoạn phân vùng của server đó bị ảnh hưởng ($\approx \frac{1}{N}$ số key di chuyển). Các key ở phân vùng khác giữ nguyên 100%.
4. **Vai trò của Virtual Nodes (Node ảo)**:
   - Nếu mỗi Server chỉ có 1 vị trí vật lý, sự phân bố có thể bị lệch (một server gánh quá nhiều key, server khác rảnh rỗi).
   - Virtual Nodes nhân bản mỗi server thành $V$ vị trí ảo (ví dụ `S001#1`, `S001#2`,... `S001#20`) rải đều khắp Hash Ring. Điều này giúp cân bằng tải tuyệt đối giữa các máy chủ vật lý.

---

## PHẦN 5. LUỒNG DỮ LIỆU TOÀN ỨNG DỤNG (DATA FLOW)

### Sơ đồ Sequence Diagram khi Thêm Server

```mermaid
sequenceDiagram
    actor User as Người dùng
    participant UI as TraditionalScreen / ConsistentScreen
    participant Dialog as QuantityActionDialog
    participant VM as HashingViewModel
    participant Repo as HashingRepository
    participant Algo as Traditional / Consistent Hashing
    
    User->>UI: Nhấn nút "Thêm server"
    UI->>Dialog: Hiển thị Dialog (Chọn số lượng & Nhập tên)
    User->>Dialog: Nhập "Server E", nhấn "Xác nhận"
    Dialog->>UI: Callback onConfirmNames(["Server E"])
    UI->>VM: Gọi addServersWithNames(["Server E"])
    VM->>Repo: Gọi repository.addServersWithNames(...)
    Repo->>Repo: Sinh ID mới "S005" từ serverCounter
    Repo->>Algo: Gọi addServer(HashServer("S005", "Server E"))
    Algo->>Algo: Băm ID, tính lại phân phối & RehashingStats
    Repo->>VM: Cập nhật và trả về HashingSnapshot mới
    VM->>UI: Phát StateFlow HashingUiState mới
    UI->>User: Giao diện tự động vẽ lại bảng phân phối & Hash Ring mới
```

---

## PHẦN 6. PHÂN TÍCH CHI TIẾT 8 MÀN HÌNH GIAO DIỆN

1. **`HomeScreen.kt`**: Màn hình chào mừng, hiển thị tổng quan số lượng server/key và 2 thẻ điều hướng chính đến Traditional & Consistent Hashing.
2. **`TraditionalHashingScreen.kt`**: Mô phỏng thuật toán Modulo Hashing, bảng phân phối modulo, biểu đồ cột số key/server và bảng điều chỉnh mô phỏng.
3. **`ConsistentHashingScreen.kt`**: Trực quan hóa vòng băm Hash Ring qua Canvas, nút động "Cập nhật vòng băm", danh sách phân phối sau cập nhật.
4. **`VirtualNodesScreen.kt`**: Cấu hình bật/tắt Virtual Nodes và điều chỉnh số lượng $1..20$ node/server, hiển thị trước bản xem trước Hash Ring.
5. **`RehashingScreen.kt`**: Xem báo cáo Rehashing chi tiết khi thay đổi cấu hình server, hỗ trợ Toggle chuyển đổi giữa kết quả Traditional và Consistent.
6. **`ComparisonScreen.kt`**: Màn hình so sánh song song 2 thuật toán trên cùng tập dữ liệu đầu vào, cho phép chỉnh trực tiếp số server ($1..500$) và key ($0..10.000$).
7. **`KeyLookupScreen.kt`**: Tra cứu chi tiết 1 key cụ thể qua 3 trạng thái (A: Chưa có key, B: Đã chọn key - chờ nhấn Tra cứu, C: Đã tra cứu - hiển thị phép modulo và vẽ đường đi Clockwise Walk trên Canvas).
8. **`ServerLookupScreen.kt`**: Lọc và hiển thị danh sách các key được gán cho một Server cụ thể theo cả 2 thuật toán.

---

## PHẦN 7. TỔNG HỢP KIẾN THỨC KOTLIN & JETPACK COMPOSE TRONG DỰ ÁN

| Kiến thức | File đang sử dụng | Giải thích vai trò |
|---|---|---|
| `@Composable` | Tất cả file trong `ui/screen` & `components` | Đánh dấu hàm dựng giao diện khai báo (Declarative UI). |
| `remember` & `mutableStateOf` | `KeyLookupScreen`, `QuantityActionDialog` | Dữ lại biến trạng thái cục bộ qua các lần Recomposition. |
| `LaunchedEffect` | `KeyLookupScreen`, `AppNavigation` | Thực thi side-effect bất đồng bộ khi key hoặc snapshot thay đổi. |
| `StateFlow` & `collectAsStateWithLifecycle` | `HashingViewModel`, `AppNavigation` | Dòng dữ liệu reactive theo đúng vòng đời Android, phát snapshot mới cho UI. |
| `sealed class` | `Screen.kt` | Định nghĩa danh sách các tuyến đường điều hướng cố định, an toàn kiểu dữ liệu. |
| `TreeMap` | `ConsistentHashing.kt` | Cấu trúc dữ liệu cây đỏ-đen tự sắp xếp các vị trí băm tăng dần, hỗ trợ `ceilingEntry()`. |
| `Canvas` | `HashRingCanvas.kt` | Công cụ vẽ đồ họa 2D tùy chỉnh trên màn hình (vẽ hình tròn ring, các chấm node, vạch chia, cung màu). |

---

## PHẦN 8. BỘ CÂU HỎI & CÂU TRẢ LỜI BẢO VỆ ĐỒ ÁN (10 NHÓM)

### Nhóm 1. Kiến trúc & Quản lý Dữ liệu
- **Q1: Làm sao em đảm bảo hai thuật toán so sánh công bằng trên cùng dữ liệu?**
  - *Trả lời*: Em sử dụng Repository Pattern (`HashingRepository`). Repository quản lý một danh sách `servers` và `keys` duy nhất. Mỗi khi dữ liệu thay đổi, Repository truyền cùng tập dữ liệu này cho cả 2 instance `TraditionalHashing` và `ConsistentHashing` tính toán.
- **Q2: Tại sao lại dùng StateFlow thay vì LiveData?**
  - *Trả lời*: StateFlow thuộc Kotlin Coroutines Flow, có hiệu năng cao hơn, hỗ trợ immutability tốt hơn và tương thích hoàn hảo với Jetpack Compose qua `collectAsStateWithLifecycle()`.

### Nhóm 2. Thuật toán Hashing
- **Q3: Tại sao lại dùng hàm băm FNV-1a mà không dùng MD5 hay SHA-256?**
  - *Trả lời*: FNV-1a là hàm băm phi mã hóa (non-cryptographic hash) có tốc độ tính toán cực nhanh, độ phân bố đều tốt và tốn rất ít tài nguyên CPU, cực kỳ thích hợp cho các hệ thống Distributed Caching và Load Balancing.
- **Q4: Tại sao trong thuật toán em băm `key.id` mà không băm `key.value`?**
  - *Trả lời*: ID là định danh duy nhất và cố định trong suốt vòng đời của key. Tên hay giá trị (`value`) có thể đổi hoặc trùng lặp. Băm theo ID đảm bảo tính ổn định của vị trí băm.

### Nhóm 3. Virtual Nodes & Rehashing
- **Q5: Virtual Nodes giải quyết vấn đề gì trong Consistent Hashing?**
  - *Trả lời*: Virtual Nodes giải quyết vấn đề mất cân bằng tải (Hotspot / Data Skew). Bằng cách nhân bản mỗi server vật lý thành nhiều node ảo trên vòng băm, key sẽ được phân phối đều hơn giữa các máy chủ.

---

## PHẦN 9. NHỮNG ĐIỂM CẦN CẢNH BẢO & LƯU Ý KIẾN TRÚC

1. **Giới hạn hiển thị trên Canvas**: Khi cấu hình 500 server và 10.000 key, việc vẽ 10.000 nhãn chữ lên Canvas nhỏ sẽ làm chật màn hình. Do đó Canvas được tối ưu hóa chỉ vẽ tập đại diện node chính, trong khi thuật toán bên dưới vẫn tính toán đầy đủ 10.000 key trong bảng thống kê.
2. **Bộ đếm ID độc lập**: `serverCounter` và `keyCounter` trong `HashingRepository` được thiết kế không giảm khi xóa phần tử để tránh hiện tượng tái sử dụng ID cũ (vi phạm tính ổn định định danh).

---

## PHẦN 10. TỔNG KẾT

Tài liệu này tổng hợp toàn bộ tri thức kiến trúc, thuật toán, luồng dữ liệu và chi tiết từng file code của dự án **Consistent Hashing Visualizer**. Dự án đã được build thành công, pass 100% các bài Unit Test tự động và sẵn sàng cho buổi bảo vệ đồ án!
