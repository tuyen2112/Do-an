import React, { useState, useEffect } from 'react';
import { useParams } from 'react-router-dom';
import { Card, Button, Row, Col, Descriptions, Spin, message, Image, Tag, Calendar, Modal, Form, DatePicker, Select, Input } from 'antd';
import { CalendarOutlined, ClockCircleOutlined, StarOutlined, UserOutlined, PhoneOutlined } from '@ant-design/icons';
import { useDispatch } from 'react-redux';
import { addToCart } from '../features/cart/cartSlice';
import serviceService from '../services/serviceService';

const { Option } = Select;
const { TextArea } = Input;

const ServiceDetailPage = () => {
  const { id } = useParams();
  const dispatch = useDispatch();
  const [service, setService] = useState(null);
  const [loading, setLoading] = useState(true);
  const [bookingModalVisible, setBookingModalVisible] = useState(false);
  const [bookingForm] = Form.useForm();

  useEffect(() => {
    fetchService();
  }, [id]);

  const fetchService = async () => {
    setLoading(true);
    try {
      const response = await serviceService.getServiceById(id);
      setService(response);
    } catch (error) {
      console.error('Error fetching service:', error);
      message.error('Failed to load service details');
    } finally {
      setLoading(false);
    }
  };

  const handleBookService = () => {
    dispatch(addToCart({
      id: service.id,
      name: service.name,
      price: service.price,
      image: service.image,
      type: 'service',
    }));
    message.success('Service added to cart!');
  };

  const handleBookingSubmit = (values) => {
    console.log('Booking values:', values);
    // Here you would typically call the booking API
    message.success('Booking request submitted successfully!');
    setBookingModalVisible(false);
    bookingForm.resetFields();
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <Spin size="large" />
      </div>
    );
  }

  if (!service) {
    return (
      <div className="min-h-screen bg-gray-50 flex items-center justify-center">
        <div className="text-center">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">Service not found</h2>
          <p className="text-gray-600">The service you're looking for doesn't exist.</p>
        </div>
      </div>
    );
  }

  const images = [
    service.image,
    'https://via.placeholder.com/400x300?text=Service+Image+2',
    'https://via.placeholder.com/400x300?text=Service+Image+3',
    'https://via.placeholder.com/400x300?text=Service+Image+4',
  ];

  const timeSlots = [
    '09:00', '09:30', '10:00', '10:30', '11:00', '11:30',
    '13:00', '13:30', '14:00', '14:30', '15:00', '15:30',
    '16:00', '16:30', '17:00', '17:30', '18:00', '18:30',
  ];

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <Row gutter={[48, 24]}>
          {/* Service Images */}
          <Col xs={24} lg={12}>
            <Card className="shadow-sm">
              <Image.PreviewGroup>
                <Image
                  src={service.image || 'https://via.placeholder.com/600x400'}
                  alt={service.name}
                  className="w-full rounded-lg"
                />
              </Image.PreviewGroup>
              
              {/* Thumbnail Gallery */}
              <div className="mt-4 flex space-x-2">
                {images.map((img, index) => (
                  <Image
                    key={index}
                    src={img}
                    alt={`${service.name} ${index + 1}`}
                    width={80}
                    height={60}
                    className="rounded cursor-pointer border-2 border-gray-200 hover:border-pink-400"
                  />
                ))}
              </div>
            </Card>
          </Col>

          {/* Service Info */}
          <Col xs={24} lg={12}>
            <div className="space-y-6">
              {/* Service Title & Rating */}
              <div>
                <h1 className="text-3xl font-bold text-gray-900 mb-2">{service.name}</h1>
                <div className="flex items-center space-x-4 mb-4">
                  <div className="flex items-center">
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-1" />
                    <StarOutlined className="text-yellow-400 mr-2" />
                    <span className="text-gray-600">4.8 (156 reviews)</span>
                  </div>
                  <Tag color="green">Available</Tag>
                </div>
              </div>

              {/* Price & Duration */}
              <div className="flex items-center space-x-6">
                <div>
                  <span className="text-3xl font-bold text-pink-600">${service.price}</span>
                </div>
                <div className="flex items-center text-gray-600">
                  <ClockCircleOutlined className="mr-2" />
                  <span className="text-lg">{service.duration} minutes</span>
                </div>
              </div>

              {/* Description */}
              <div>
                <h3 className="text-lg font-semibold text-gray-900 mb-2">Description</h3>
                <p className="text-gray-600 leading-relaxed">{service.description}</p>
              </div>

              {/* Service Details */}
              <div>
                <Descriptions title="Service Details" column={1} bordered>
                  <Descriptions.Item label="Category">
                    {service.category || 'Beauty Service'}
                  </Descriptions.Item>
                  <Descriptions.Item label="Duration">
                    {service.duration} minutes
                  </Descriptions.Item>
                  <Descriptions.Item label="Price">
                    ${service.price}
                  </Descriptions.Item>
                  <Descriptions.Item label="Availability">
                    <span className="text-green-600 font-medium">Available</span>
                  </Descriptions.Item>
                </Descriptions>
              </div>

              {/* Action Buttons */}
              <div className="flex space-x-4">
                <Button
                  type="primary"
                  size="large"
                  icon={<CalendarOutlined />}
                  onClick={() => setBookingModalVisible(true)}
                  className="flex-1 bg-pink-600 border-pink-600 hover:bg-pink-700"
                >
                  Book Appointment
                </Button>
                <Button
                  size="large"
                  onClick={handleBookService}
                  className="border-gray-300"
                >
                  Add to Cart
                </Button>
              </div>

              {/* What's Included */}
              <div className="bg-gray-50 p-4 rounded-lg">
                <h4 className="font-semibold text-gray-900 mb-2">What's included:</h4>
                <ul className="text-sm text-gray-600 space-y-1">
                  <li>• Professional consultation</li>
                  <li>• High-quality products</li>
                  <li>• Expert service provider</li>
                  <li>• Post-service care instructions</li>
                </ul>
              </div>
            </div>
          </Col>
        </Row>

        {/* Additional Sections */}
        <div className="mt-16">
          {/* How It Works */}
          <Card title="How It Works" className="mb-8">
            <Row gutter={[24, 24]}>
              <Col xs={24} md={8}>
                <div className="text-center">
                  <div className="w-16 h-16 bg-pink-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <span className="text-2xl font-bold text-pink-600">1</span>
                  </div>
                  <h4 className="font-semibold mb-2">Book Appointment</h4>
                  <p className="text-gray-600">Choose your preferred date and time</p>
                </div>
              </Col>
              <Col xs={24} md={8}>
                <div className="text-center">
                  <div className="w-16 h-16 bg-pink-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <span className="text-2xl font-bold text-pink-600">2</span>
                  </div>
                  <h4 className="font-semibold mb-2">Get Confirmation</h4>
                  <p className="text-gray-600">Receive confirmation and reminders</p>
                </div>
              </Col>
              <Col xs={24} md={8}>
                <div className="text-center">
                  <div className="w-16 h-16 bg-pink-100 rounded-full flex items-center justify-center mx-auto mb-4">
                    <span className="text-2xl font-bold text-pink-600">3</span>
                  </div>
                  <h4 className="font-semibold mb-2">Enjoy Service</h4>
                  <p className="text-gray-600">Relax and enjoy your beauty treatment</p>
                </div>
              </Col>
            </Row>
          </Card>

          {/* Reviews Section */}
          <Card title="Customer Reviews">
            <div className="text-center py-8">
              <p className="text-gray-600">Reviews coming soon...</p>
            </div>
          </Card>
        </div>
      </div>

      {/* Booking Modal */}
      <Modal
        title="Book Appointment"
        open={bookingModalVisible}
        onCancel={() => setBookingModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={bookingForm}
          layout="vertical"
          onFinish={handleBookingSubmit}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="date"
                label="Preferred Date"
                rules={[{ required: true, message: 'Please select a date' }]}
              >
                <DatePicker className="w-full" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="time"
                label="Preferred Time"
                rules={[{ required: true, message: 'Please select a time' }]}
              >
                <Select placeholder="Select time">
                  {timeSlots.map(time => (
                    <Option key={time} value={time}>{time}</Option>
                  ))}
                </Select>
              </Form.Item>
            </Col>
          </Row>

          <Form.Item
            name="name"
            label="Full Name"
            rules={[{ required: true, message: 'Please enter your name' }]}
          >
            <Input prefix={<UserOutlined />} placeholder="Enter your full name" />
          </Form.Item>

          <Form.Item
            name="phone"
            label="Phone Number"
            rules={[{ required: true, message: 'Please enter your phone number' }]}
          >
            <Input prefix={<PhoneOutlined />} placeholder="Enter your phone number" />
          </Form.Item>

          <Form.Item
            name="notes"
            label="Special Requests"
          >
            <TextArea rows={3} placeholder="Any special requests or notes..." />
          </Form.Item>

          <Form.Item>
            <Button
              type="primary"
              htmlType="submit"
              className="w-full bg-pink-600 border-pink-600"
            >
              Book Appointment
            </Button>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default ServiceDetailPage; 