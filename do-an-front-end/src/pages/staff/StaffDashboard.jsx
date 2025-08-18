import React from 'react';
import { Card, Row, Col, Statistic, Button, Calendar } from 'antd';
import { CalendarOutlined, UserOutlined, ClockCircleOutlined, CheckCircleOutlined } from '@ant-design/icons';

const StaffDashboard = () => {
  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-2">Staff Dashboard</h1>
          <p className="text-gray-600">Manage your appointments and schedule</p>
        </div>

        <Row gutter={[24, 24]}>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Today's Appointments"
                value={8}
                prefix={<CalendarOutlined />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Completed Today"
                value={5}
                prefix={<CheckCircleOutlined />}
                valueStyle={{ color: '#1890ff' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Pending"
                value={3}
                prefix={<ClockCircleOutlined />}
                valueStyle={{ color: '#fa8c16' }}
              />
            </Card>
          </Col>
          <Col xs={24} sm={12} lg={6}>
            <Card>
              <Statistic
                title="Total Customers"
                value={156}
                prefix={<UserOutlined />}
                valueStyle={{ color: '#722ed1' }}
              />
            </Card>
          </Col>
        </Row>

        <Row gutter={[24, 24]} className="mt-8">
          <Col xs={24} lg={16}>
            <Card title="My Schedule">
              <Calendar fullscreen={false} />
            </Card>
          </Col>
          <Col xs={24} lg={8}>
            <Card title="Today's Appointments">
              <div className="space-y-4">
                <div className="border-l-4 border-blue-500 pl-4">
                  <h4 className="font-medium">Makeup Session</h4>
                  <p className="text-sm text-gray-600">9:00 AM - Sarah Johnson</p>
                </div>
                <div className="border-l-4 border-green-500 pl-4">
                  <h4 className="font-medium">Facial Treatment</h4>
                  <p className="text-sm text-gray-600">10:30 AM - Emily Davis</p>
                </div>
                <div className="border-l-4 border-orange-500 pl-4">
                  <h4 className="font-medium">Hair Styling</h4>
                  <p className="text-sm text-gray-600">2:00 PM - Maria Garcia</p>
                </div>
              </div>
            </Card>
          </Col>
        </Row>

        <Card className="mt-8">
          <div className="text-center py-16">
            <h2 className="text-2xl font-bold text-gray-900 mb-4">Staff Dashboard Coming Soon</h2>
            <p className="text-gray-600 mb-8">
              This will include appointment management, customer information, and work schedule features.
            </p>
            <div className="space-x-4">
              <Button type="primary" className="bg-pink-600 border-pink-600">
                View Schedule
              </Button>
              <Button type="default">Manage Appointments</Button>
              <Button type="default">Customer History</Button>
              <Button type="default">Update Status</Button>
            </div>
          </div>
        </Card>
      </div>
    </div>
  );
};

export default StaffDashboard; 