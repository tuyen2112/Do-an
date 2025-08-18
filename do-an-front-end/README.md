# Beauty Salon Frontend

Frontend cho hệ thống quản lý salon làm đẹp và bán mỹ phẩm, được xây dựng với React, Redux, Ant Design và Tailwind CSS.

## Tính năng

### Giao diện Công khai
- **Trang chủ**: Banner, dịch vụ nổi bật, sản phẩm hot
- **Danh sách sản phẩm**: Tìm kiếm, lọc, phân trang
- **Chi tiết sản phẩm**: Gallery ảnh, thông tin chi tiết, thêm vào giỏ hàng
- **Danh sách dịch vụ**: Tìm kiếm, lọc theo loại, giá
- **Chi tiết dịch vụ**: Thông tin dịch vụ, form đặt lịch
- **Giỏ hàng**: Quản lý sản phẩm, tính tổng tiền, áp dụng mã giảm giá

### Giao diện Khách hàng (Đã đăng nhập)
- **Dashboard**: Thông tin cá nhân, lịch sử đặt lịch/đơn hàng, điểm tích lũy
- **Đặt lịch**: Chọn dịch vụ, ngày giờ, nhân viên
- **Quản lý profile**: Cập nhật thông tin, đổi mật khẩu

### Giao diện Admin (Placeholder)
- Dashboard tổng quan
- Quản lý sản phẩm, dịch vụ, nhân viên, khách hàng
- Quản lý đơn hàng, đặt lịch, mã giảm giá

### Giao diện Staff (Placeholder)
- Lịch làm việc
- Quản lý lịch hẹn
- Thông tin khách hàng

## Công nghệ sử dụng

- **React 18**: Framework chính
- **Redux Toolkit**: State management
- **React Router**: Routing
- **Ant Design**: UI components
- **Tailwind CSS**: Styling
- **Axios**: HTTP client
- **React Notifications**: Thông báo

## Cài đặt và chạy

### Yêu cầu
- Node.js 16+
- npm hoặc yarn

### Cài đặt dependencies
```bash
npm install
```

### Chạy development server
```bash
npm start
```

Ứng dụng sẽ chạy tại `http://localhost:3000`

### Build production
```bash
npm run build
```

## Cấu trúc thư mục

```
src/
├── components/          # Components tái sử dụng
│   ├── Header.jsx
│   ├── Footer.jsx
│   ├── ProtectedRoute.jsx
│   └── LoadingSpinner.jsx
├── features/           # Redux slices
│   ├── auth/
│   ├── cart/
│   ├── notification/
│   └── user/
├── hooks/              # Custom hooks
│   ├── useAuth.jsx
│   └── useCart.jsx
├── pages/              # Các trang
│   ├── HomePage.jsx
│   ├── LoginPage.jsx
│   ├── RegisterPage.jsx
│   ├── ProductListPage.jsx
│   ├── ProductDetailPage.jsx
│   ├── ServiceListPage.jsx
│   ├── ServiceDetailPage.jsx
│   ├── CartPage.jsx
│   ├── BookingPage.jsx
│   ├── customer/
│   ├── admin/
│   └── staff/
├── services/           # API services
│   ├── api.js
│   ├── authService.jsx
│   ├── productService.jsx
│   ├── serviceService.jsx
│   ├── bookingService.jsx
│   ├── orderService.jsx
│   ├── userService.jsx
│   ├── notificationService.jsx
│   └── staffService.jsx
├── App.jsx
└── index.js
```

## API Endpoints

Dự án được thiết kế để làm việc với backend Spring Boot tại `http://localhost:8080/api`

### Authentication
- `POST /api/auth/login` - Đăng nhập
- `POST /api/auth/signup` - Đăng ký

### Products
- `GET /api/products` - Lấy danh sách sản phẩm
- `GET /api/products/{id}` - Lấy chi tiết sản phẩm
- `POST /api/products` - Tạo sản phẩm (admin)
- `PUT /api/products/{id}` - Cập nhật sản phẩm (admin)
- `DELETE /api/products/{id}` - Xóa sản phẩm (admin)

### Services
- `GET /api/services` - Lấy danh sách dịch vụ
- `GET /api/services/{id}` - Lấy chi tiết dịch vụ
- `POST /api/services` - Tạo dịch vụ (admin)
- `PUT /api/services/{id}` - Cập nhật dịch vụ (admin)
- `DELETE /api/services/{id}` - Xóa dịch vụ (admin)

### Bookings
- `POST /api/bookings` - Tạo booking
- `GET /api/bookings/my-bookings` - Lấy booking của user
- `GET /api/bookings/{id}` - Lấy chi tiết booking

### Orders
- `POST /api/orders` - Tạo đơn hàng
- `GET /api/orders/my-orders` - Lấy đơn hàng của user
- `GET /api/orders/{id}` - Lấy chi tiết đơn hàng

## Tính năng chính

### Authentication & Authorization
- JWT token authentication
- Role-based access control (admin, staff, user)
- Protected routes
- Auto-logout khi token hết hạn

### Shopping Cart
- Thêm/xóa sản phẩm
- Cập nhật số lượng
- Tính tổng tiền
- Lưu trữ local

### Booking System
- Chọn dịch vụ
- Chọn ngày giờ
- Chọn nhân viên
- Form thông tin khách hàng

### Responsive Design
- Mobile-first approach
- Responsive trên tất cả thiết bị
- Touch-friendly interface

## Development

### Code Style
- Sử dụng functional components với hooks
- ES6+ syntax
- Consistent naming conventions
- Component-based architecture

### State Management
- Redux Toolkit cho global state
- Local state cho component-specific data
- Async thunks cho API calls

### Styling
- Tailwind CSS cho utility classes
- Ant Design components
- Custom CSS cho specific styling

## Deployment

### Build
```bash
npm run build
```

### Environment Variables
Tạo file `.env` trong thư mục gốc:
```
REACT_APP_API_URL=http://localhost:8080/api
```

## Contributing

1. Fork the repository
2. Create feature branch
3. Commit changes
4. Push to branch
5. Create Pull Request

## License

MIT License 