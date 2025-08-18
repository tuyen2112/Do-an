import React, { useState, useEffect } from 'react';
import { Card, Row, Col, Statistic, Table, Tag, Button, Tabs, Avatar, Progress } from 'antd';
import { UserOutlined, CalendarOutlined, ShoppingOutlined, GiftOutlined, BellOutlined } from '@ant-design/icons';
import { useSelector, useDispatch } from 'react-redux';
import { fetchUserProfile } from '../../features/user/userSlice';
import { fetchNotifications, getUnreadCount } from '../../features/notification/notificationSlice';
import bookingService from '../../services/bookingService';
import orderService from '../../services/orderService';

const { TabPane } = Tabs;

const CustomerDashboard = () => {
  const dispatch = useDispatch();
  const { profile, loading } = useSelector((state) => state.user);
  const { notifications, unreadCount } = useSelector((state) => state.notification);
  const { isAuthenticated } = useSelector((state) => state.auth);
  
  const [bookings, setBookings] = useState([]);
  const [orders, setOrders] = useState([]);
  const [loadingBookings, setLoadingBookings] = useState(false);
  const [loadingOrders, setLoadingOrders] = useState(false);

  useEffect(() => {
    if (isAuthenticated) {
      dispatch(fetchUserProfile());
      dispatch(fetchNotifications({ page: 0, size: 10 }));
      dispatch(getUnreadCount());
      fetchBookings();
      fetchOrders();
    }
  }, [dispatch, isAuthenticated]);

  const fetchBookings = async () => {
    setLoadingBookings(true);
    try {
      const response = await bookingService.getMyBookings({ page: 0, size: 10 });
      setBookings(response.content || []);
    } catch (error) {
      console.error('Error fetching bookings:', error);
    } finally {
      setLoadingBookings(false);
    }
  };

  const fetchOrders = async () => {
    setLoadingOrders(true);
    try {
      const response = await orderService.getMyOrders({ page: 0, size: 10 });
      setOrders(response.content || []);
    } catch (error) {
      console.error('Error fetching orders:', error);
    } finally {
      setLoadingOrders(false);
    }
  };

  const getStatusColor = (status) => {
    switch (status?.toLowerCase()) {
      case 'pending':
        return 'orange';
      case 'confirmed':
        return 'blue';
      case 'completed':
        return 'green';
      case 'cancelled':
        return 'red';
      default:
        return 'default';
    }
  };

  const bookingColumns = [
    {
      title: 'Service',
      dataIndex: 'serviceName',
      key: 'serviceName',
    },
    {
      title: 'Date',
      dataIndex: 'bookingDate',
      key: 'bookingDate',
      render: (date) => new Date(date).toLocaleDateString(),
    },
    {
      title: 'Time',
      dataIndex: 'bookingTime',
      key: 'bookingTime',
    },
    {
      title: 'Staff',
      dataIndex: 'staffName',
      key: 'staffName',
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>
          {status?.toUpperCase()}
        </Tag>
      ),
    },
    {
      title: 'Actions',
      key: 'actions',
      render: (_, record) => (
        <Button size="small" type="link">
          View Details
        </Button>
      ),
    },
  ];

  const orderColumns = [
    {
      title: 'Order ID',
      dataIndex: 'id',
      key: 'id',
    },
    {
      title: 'Items',
      dataIndex: 'itemCount',
      key: 'itemCount',
      render: (_, record) => record.items?.length || 0,
    },
    {
      title: 'Total',
      dataIndex: 'total',
      key: 'total',
      render: (total) => `$${total?.toFixed(2)}`,
    },
    {
      title: 'Date',
      dataIndex: 'createdAt',
      key: 'createdAt',
      render: (date) => new Date(date).toLocaleDateString(),
    },
    {
      title: 'Status',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Tag color={getStatusColor(status)}>
          {status?.toUpperCase()}
        </Tag>
      ),
    },
    {
      title: 'Actions',
      key: 'actions',
      render: (_, record) => (
        <Button size="small" type="link">
          View Details
        </Button>
      ),
    },
  ];

  if (!isAuthenticated) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Please login to access your dashboard</h2>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Welcome back, {profile?.fullName || 'Customer'}!</h1>
          <p className="text-gray-600">Manage your appointments, orders, and account settings</p>
        </div>

        {/* Stats Cards */}
        <Row gutter={[24, 24]} className="mb-8">
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Upcoming Appointments"
                value={bookings.filter(b => b.status === 'confirmed').length}
                prefix={<CalendarOutlined />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Total Orders"
                value={orders.length}
                prefix={<ShoppingOutlined />}
                valueStyle={{ color: '#1890ff' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Loyalty Points"
                value={profile?.loyaltyPoints || 0}
                prefix={<GiftOutlined />}
                valueStyle={{ color: '#722ed1' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Unread Notifications"
                value={unreadCount}
                prefix={<BellOutlined />}
                valueStyle={{ color: '#fa8c16' }}
              />
            </Card>
          </Col>
        </Row>

        {/* Main Content */}
        <Row gutter={[24, 24]}>
          {/* Profile & Quick Actions */}
          <Col xs={24} lg={8}>
            <Card title="Profile Information" className="mb-6">
              <div className="text-center mb-4">
                <Avatar size={64} icon={<UserOutlined />} className="mb-2" />
                <h3 className="font-semibold">{profile?.fullName}</h3>
                <p className="text-gray-600">{profile?.email}</p>
              </div>
              
              <div className="space-y-3">
                <div>
                  <label className="text-sm text-gray-500">Phone</label>
                  <p>{profile?.phone || 'Not provided'}</p>
                </div>
                <div>
                  <label className="text-sm text-gray-500">Member Since</label>
                  <p>{profile?.createdAt ? new Date(profile.createdAt).toLocaleDateString() : 'N/A'}</p>
                </div>
                <div>
                  <label className="text-sm text-gray-500">Loyalty Tier</label>
                  <p className="capitalize">{profile?.tier || 'Bronze'}</p>
                </div>
              </div>

              <div className="mt-6">
                <Button type="primary" block className="bg-pink-600 border-pink-600">
                  Edit Profile
                </Button>
              </div>
            </Card>

            {/* Loyalty Progress */}
            <Card title="Loyalty Progress">
              <div className="text-center mb-4">
                <Progress
                  type="circle"
                  percent={75}
                  format={(percent) => `${percent}%`}
                  strokeColor="#pink-600"
                />
              </div>
              <p className="text-center text-gray-600">
                {profile?.loyaltyPoints || 0} / 1000 points to next tier
              </p>
            </Card>
          </Col>

          {/* Main Dashboard Content */}
          <Col xs={24} lg={16}>
            <Card>
              <Tabs defaultActiveKey="bookings">
                <TabPane tab="My Appointments" key="bookings">
                  <Table
                    columns={bookingColumns}
                    dataSource={bookings}
                    loading={loadingBookings}
                    rowKey="id"
                    pagination={false}
                    size="small"
                  />
                  {bookings.length === 0 && !loadingBookings && (
                    <div className="text-center py-8">
                      <p className="text-gray-500">No appointments found</p>
                      <Button type="primary" className="mt-4 bg-pink-600 border-pink-600">
                        Book Appointment
                      </Button>
                    </div>
                  )}
                </TabPane>

                <TabPane tab="My Orders" key="orders">
                  <Table
                    columns={orderColumns}
                    dataSource={orders}
                    loading={loadingOrders}
                    rowKey="id"
                    pagination={false}
                    size="small"
                  />
                  {orders.length === 0 && !loadingOrders && (
                    <div className="text-center py-8">
                      <p className="text-gray-500">No orders found</p>
                      <Button type="primary" className="mt-4 bg-pink-600 border-pink-600">
                        Shop Now
                      </Button>
                    </div>
                  )}
                </TabPane>

                <TabPane tab="Notifications" key="notifications">
                  <div className="space-y-4">
                    {notifications.map((notification) => (
                      <div key={notification.id} className="border-b border-gray-200 pb-4 last:border-b-0">
                        <div className="flex justify-between items-start">
                          <div>
                            <h4 className="font-medium">{notification.title}</h4>
                            <p className="text-gray-600 text-sm">{notification.message}</p>
                            <p className="text-gray-400 text-xs mt-1">
                              {new Date(notification.createdAt).toLocaleDateString()}
                            </p>
                          </div>
                          {!notification.isRead && (
                            <div className="w-2 h-2 bg-pink-600 rounded-full"></div>
                          )}
                        </div>
                      </div>
                    ))}
                    {notifications.length === 0 && (
                      <div className="text-center py-8">
                        <p className="text-gray-500">No notifications</p>
                      </div>
                    )}
                  </div>
                </TabPane>
              </Tabs>
            </Card>
          </Col>
        </Row>

        {/* Quick Actions */}
        <Row gutter={[24, 24]} className="mt-8">
          <Col xs={24} md={8}>
            <Card className="text-center">
              <CalendarOutlined className="text-3xl text-pink-600 mb-4" />
              <h3 className="font-semibold mb-2">Book New Appointment</h3>
              <p className="text-gray-600 mb-4">Schedule your next beauty service</p>
              <Button type="primary" className="bg-pink-600 border-pink-600">
                Book Now
              </Button>
            </Card>
          </Col>
          <Col xs={24} md={8}>
            <Card className="text-center">
              <ShoppingOutlined className="text-3xl text-pink-600 mb-4" />
              <h3 className="font-semibold mb-2">Shop Products</h3>
              <p className="text-gray-600 mb-4">Browse our beauty products</p>
              <Button type="primary" className="bg-pink-600 border-pink-600">
                Shop Now
              </Button>
            </Card>
          </Col>
          <Col xs={24} md={8}>
            <Card className="text-center">
              <GiftOutlined className="text-3xl text-pink-600 mb-4" />
              <h3 className="font-semibold mb-2">Redeem Points</h3>
              <p className="text-gray-600 mb-4">Use your loyalty points</p>
              <Button type="primary" className="bg-pink-600 border-pink-600">
                Redeem
              </Button>
            </Card>
          </Col>
        </Row>
      </div>
    </div>
  );
};

export default CustomerDashboard; 