You are developing an offline Android-based POS system for Jetzl Motorparts using Kotlin, Jetpack Compose, and Room Database (local storage only). This system will manage item sales, services, inventory, and QR code-based item recognition.

💳 1. Core POS System (Sales)
Staff can add items to the cart by:

Scanning a QR code using the phone’s camera (each item has a unique code).

Manual selection from a list (optional).

Display item name, price, and stock.

Adjust item quantity before checkout.

Auto-calculate total and reduce stock after payment.

Optional: Generate a simple receipt as a view or downloadable file.

🛠️ 2. Service Scheduling
List of predefined services (e.g., oil change, tune-up, tire replacement).

Staff can:

Schedule a service appointment with customer name, contact number, vehicle type, and selected service.

Set service date and time.

App shows:

"Today's Services"

"Upcoming Services"

"Completed Services" (mark manually).

Optional: Assign a mechanic (just a name field, no need for user roles).

📷 3. QR Code-Based Item Recognition
Each item in the inventory will have a QR code auto-generated upon creation.

App uses the camera to scan QR codes, retrieve item info, and auto-fill POS form.

QR code generation (bitmap) stored locally and optionally shown or exported for label printing.

📦 4. Inventory Management
CRUD interface for items:

Item Name

Category

Price

Quantity/Stock

Auto-generated QR code

Show low-stock warnings.

Searchable item list.

Optional: Inventory activity logs (add, edit, delete).

⚙️ 5. Architecture & Tech Stack
Jetpack Compose for modern, declarative UI.

Room Database for offline-first local data storage.

MVVM architecture.

Use CameraX or ML Kit for QR scanning.

QR Code generation using libraries like ZXing.

🎨 6. UI/UX Design Guidelines
Theme: Clean and professional (suggested: dark red + gray or orange + black).

Touch-friendly interface with large buttons and clear fonts.

Screen structure:

Dashboard (POS, Services, Inventory, QR Scanner)

POS Screen

Inventory Screen

Service Scheduling Screen

QR Scanner (floating action or bottom nav)

Include feedback messages (e.g., “Service scheduled!”, “Item added to cart!”).

🔐 7. Offline Reliability
No cloud or external dependency.

All operations must persist and sync locally using Room.

All images (e.g., QR bitmaps) stored in local app storage.

Optional: Export DB or backup to local file.