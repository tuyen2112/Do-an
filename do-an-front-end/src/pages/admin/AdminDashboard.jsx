import React from 'react';
import { Card, Row, Col, Statistic, Button } from 'antd';
import { UserOutlined, ShoppingOutlined, CalendarOutlined, DollarOutlined } from '@ant-design/icons';

const AdminDashboard = () => {
  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Admin Dashboard</h1>
          <p className="text-gray-600">Manage your beauty salon operations</p>
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Total Customers"
                value={1250}
                prefix={<UserOutlined />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Total Orders"
                value={456}
                prefix={<ShoppingOutlined />}
                valueStyle={{ color: '#1890ff' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Today's Bookings"
                value={23}
                prefix={<CalendarOutlined />}
                valueStyle={{ color: '#722ed1' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Monthly Revenue"
                value={15420}
                prefix={<DollarOutlined />}
                valueStyle={{ color: '#fa8c16' }}
              />
            </Card>
          </Col>
        </Row>

        <Card className="mt-8">
          <div className="text-center py-16">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">Admin Dashboard Coming Soon</h2>
            <p className="text-gray-600 mb-8">
              This will include comprehensive management features for products, services, staff, customers, and analytics.
            </p>
            <div className="space-x-4">
              <Button type="primary" className="bg-pink-600 border-pink-600">
                Manage Products
              </Button>
              <Button type="default">Manage Services</Button>
              <Button type="default">Manage Staff</Button>
              <Button type="default">View Analytics</Button>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
};

export default AdminDashboard; 