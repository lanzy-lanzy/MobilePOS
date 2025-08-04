# Design Document

## Overview

The Jetzl Motorparts POS System is designed as a modern Android application using Jetpack Compose for UI, Room Database for local storage, and MVVM architecture pattern. The system prioritizes offline functionality, intuitive user experience, and efficient inventory management through QR code integration.

## Architecture

### High-Level Architecture

The application follows Clean Architecture principles with MVVM pattern:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Presentation  │    │     Domain      │    │      Data       │
│   (Compose UI)  │◄──►│   (Use Cases)   │◄──►│ (Room Database) │
│   ViewModels    │    │   Repositories  │    │   DAOs/Entities │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Layer Responsibilities

- **Presentation Layer**: Jetpack Compose UI components, ViewModels for state management
- **Domain Layer**: Business logic, use cases, repository interfaces
- **Data Layer**: Room database implementation, local storage, QR code generation

### Technology Stack

- **UI Framework**: Jetpack Compose with Material 3 Design
- **Database**: Room Database for offline storage
- **Camera**: CameraX for QR code scanning
- **QR Code**: ZXing library for generation and decoding
- **Architecture**: MVVM with Repository pattern
- **Dependency Injection**: Hilt (to be added)
- **Navigation**: Compose Navigation

## Components and Interfaces

### Core Components

#### 1. Database Layer

**Entities:**
```kotlin
@Entity(tableName = "items")
data class Item(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val category: String,
    val price: Double,
    val quantity: Int,
    val qrCode: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "services")
data class Service(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val estimatedDuration: Int, // in minutes
    val price: Double
)

@Entity(tableName = "service_appointments")
data class ServiceAppointment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val serviceId: String,
    val customerName: String,
    val contactNumber: String,
    val vehicleType: String,
    val scheduledDate: Long,
    val scheduledTime: String,
    val mechanicName: String?,
    val status: AppointmentStatus,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val items: List<TransactionItem>,
    val totalAmount: Double,
    val timestamp: Long = System.currentTimeMillis()
)
```

**DAOs:**
```kotlin
@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<Item>>
    
    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getItemById(id: String): Item?
    
    @Query("SELECT * FROM items WHERE qrCode = :qrCode")
    suspend fun getItemByQrCode(qrCode: String): Item?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: Item)
    
    @Update
    suspend fun updateItem(item: Item)
    
    @Delete
    suspend fun deleteItem(item: Item)
    
    @Query("SELECT * FROM items WHERE quantity <= :threshold")
    fun getLowStockItems(threshold: Int = 5): Flow<List<Item>>
}
```

#### 2. Repository Layer

```kotlin
interface ItemRepository {
    fun getAllItems(): Flow<List<Item>>
    suspend fun getItemById(id: String): Item?
    suspend fun getItemByQrCode(qrCode: String): Item?
    suspend fun insertItem(item: Item)
    suspend fun updateItem(item: Item)
    suspend fun deleteItem(item: Item)
    fun getLowStockItems(): Flow<List<Item>>
    suspend fun generateQrCodeForItem(item: Item): String
}

interface ServiceRepository {
    fun getAllServices(): Flow<List<Service>>
    fun getAllAppointments(): Flow<List<ServiceAppointment>>
    fun getTodaysAppointments(): Flow<List<ServiceAppointment>>
    fun getUpcomingAppointments(): Flow<List<ServiceAppointment>>
    suspend fun scheduleAppointment(appointment: ServiceAppointment)
    suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus)
}
```

#### 3. Use Cases

```kotlin
class ProcessSaleUseCase(
    private val itemRepository: ItemRepository,
    private val transactionRepository: TransactionRepository
) {
    suspend operator fun invoke(cartItems: List<CartItem>): Result<Transaction> {
        // Validate stock availability
        // Calculate total
        // Update inventory
        // Create transaction record
    }
}

class ScanQrCodeUseCase(
    private val itemRepository: ItemRepository,
    private val qrCodeDecoder: QrCodeDecoder
) {
    suspend operator fun invoke(qrCodeData: String): Result<Item> {
        // Decode QR code
        // Retrieve item from database
        // Return item or error
    }
}
```

#### 4. ViewModels

```kotlin
class PosViewModel(
    private val processSaleUseCase: ProcessSaleUseCase,
    private val scanQrCodeUseCase: ScanQrCodeUseCase
) : ViewModel() {
    
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()
    
    private val _totalAmount = MutableStateFlow(0.0)
    val totalAmount: StateFlow<Double> = _totalAmount.asStateFlow()
    
    fun addItemToCart(item: Item, quantity: Int) { /* Implementation */ }
    fun removeItemFromCart(itemId: String) { /* Implementation */ }
    fun updateItemQuantity(itemId: String, quantity: Int) { /* Implementation */ }
    suspend fun processCheckout(): Result<Transaction> { /* Implementation */ }
}
```

### UI Components Structure

#### Navigation Structure
```
MainActivity
├── DashboardScreen
├── PosScreen
│   ├── CartSection
│   ├── ItemSelectionSection
│   └── CheckoutSection
├── InventoryScreen
│   ├── ItemListSection
│   ├── AddEditItemDialog
│   └── LowStockWarningSection
├── ServiceScreen
│   ├── AppointmentListSection
│   ├── ScheduleAppointmentDialog
│   └── ServiceStatusSection
└── QrScannerScreen
    ├── CameraPreview
    └── ScanResultOverlay
```

## Data Models

### Core Data Models

#### Item Management
- **Item**: Core inventory item with QR code association
- **Category**: Item categorization for organization
- **StockLevel**: Current and minimum stock thresholds
- **QrCodeData**: Generated QR code bitmap and metadata

#### Transaction Management
- **Cart**: Temporary storage for items being purchased
- **CartItem**: Individual item in cart with quantity
- **Transaction**: Completed sale record
- **Receipt**: Generated receipt data for display/export

#### Service Management
- **Service**: Predefined service offerings
- **ServiceAppointment**: Scheduled service with customer details
- **AppointmentStatus**: Enum for tracking appointment states
- **Mechanic**: Simple name-based mechanic assignment

### Data Relationships

```mermaid
erDiagram
    Item ||--o{ CartItem : contains
    Item ||--|| QrCode : has
    CartItem }o--|| Transaction : belongs_to
    Service ||--o{ ServiceAppointment : scheduled_as
    ServiceAppointment ||--o| Mechanic : assigned_to
```

## Error Handling

### Error Categories

1. **Database Errors**: Connection issues, constraint violations
2. **Camera Errors**: Permission denied, hardware unavailable
3. **QR Code Errors**: Invalid format, item not found
4. **Business Logic Errors**: Insufficient stock, invalid quantities
5. **UI Errors**: Network timeouts (not applicable), validation errors

### Error Handling Strategy

```kotlin
sealed class AppError {
    object DatabaseError : AppError()
    object CameraPermissionDenied : AppError()
    object QrCodeNotRecognized : AppError()
    data class InsufficientStock(val available: Int, val requested: Int) : AppError()
    data class ValidationError(val field: String, val message: String) : AppError()
}

class ErrorHandler {
    fun handleError(error: AppError): String {
        return when (error) {
            is AppError.DatabaseError -> "Database operation failed. Please try again."
            is AppError.CameraPermissionDenied -> "Camera permission required for QR scanning."
            is AppError.QrCodeNotRecognized -> "QR code not recognized. Please try manual selection."
            is AppError.InsufficientStock -> "Only ${error.available} items available."
            is AppError.ValidationError -> "${error.field}: ${error.message}"
        }
    }
}
```

## Testing Strategy

### Unit Testing
- **ViewModels**: Test state management and business logic
- **Use Cases**: Test business rules and data transformations
- **Repositories**: Test data access and caching logic
- **Utilities**: Test QR code generation and validation

### Integration Testing
- **Database Operations**: Test Room database interactions
- **Camera Integration**: Test QR code scanning workflow
- **End-to-End Flows**: Test complete user journeys

### UI Testing
- **Compose Testing**: Test UI components and interactions
- **Navigation Testing**: Test screen transitions and state preservation
- **Accessibility Testing**: Test screen reader compatibility and touch targets

### Testing Tools
- **JUnit 5**: Unit testing framework
- **Mockk**: Mocking library for Kotlin
- **Compose Testing**: UI testing for Jetpack Compose
- **Room Testing**: In-memory database testing
- **Espresso**: Integration testing (if needed)

### Test Structure
```
src/test/
├── unit/
│   ├── viewmodels/
│   ├── usecases/
│   ├── repositories/
│   └── utils/
├── integration/
│   ├── database/
│   ├── camera/
│   └── flows/
└── ui/
    ├── screens/
    ├── components/
    └── navigation/
```

## Security Considerations

### Data Protection
- **Local Storage Encryption**: Sensitive data encrypted at rest
- **QR Code Security**: Unique, non-guessable QR codes
- **Input Validation**: All user inputs validated and sanitized
- **Permission Management**: Minimal required permissions (camera only)

### Business Logic Security
- **Stock Validation**: Prevent negative inventory
- **Price Validation**: Ensure positive pricing
- **Transaction Integrity**: Atomic operations for sales
- **Data Backup**: Secure local backup mechanisms

## Performance Considerations

### Database Optimization
- **Indexing**: Proper indexes on frequently queried fields
- **Pagination**: Large lists paginated for performance
- **Caching**: In-memory caching for frequently accessed data
- **Background Operations**: Heavy operations on background threads

### UI Performance
- **Lazy Loading**: Lists use LazyColumn for efficient rendering
- **State Management**: Minimal recomposition through proper state design
- **Image Handling**: Efficient QR code bitmap management
- **Memory Management**: Proper lifecycle-aware components

### Camera Performance
- **Resource Management**: Proper camera lifecycle management
- **Processing Optimization**: Efficient QR code detection
- **Battery Optimization**: Minimize camera usage time
- **Threading**: Camera operations on background threads