import React, { useState, useEffect } from 'react';
import { Card, Input, Select, Button, Row, Col, Pagination, Spin, Empty, Tag } from 'antd';
import { SearchOutlined, ClockCircleOutlined, StarOutlined, CalendarOutlined } from '@ant-design/icons';
import { Link } from 'react-router-dom';
import { useDispatch } from 'react-redux';
import { addToCart } from '../features/cart/cartSlice';
import serviceService from '../services/serviceService';

const { Search } = Input;
const { Option } = Select;
const { Meta } = Card;

const ServiceListPage = () => {
  const dispatch = useDispatch();
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pagination, setPagination] = useState({
    current: 1,
    pageSize: 12,
    total: 0,
  });
  const [filters, setFilters] = useState({
    search: '',
    category: '',
    priceRange: '',
    sortBy: 'name',
    sortOrder: 'asc',
  });

  useEffect(() => {
    fetchServices();
  }, [pagination.current, filters]);

  const fetchServices = async () => {
    setLoading(true);
    try {
      const params = {
        page: pagination.current - 1,
        size: pagination.pageSize,
        search: filters.search,
        category: filters.category,
        priceRange: filters.priceRange,
        sort: `${filters.sortBy},${filters.sortOrder}`,
      };

      const response = await serviceService.getAllServices(params);
      setServices(response.content || []);
      setPagination(prev => ({
        ...prev,
        total: response.totalElements,
      }));
    } catch (error) {
      console.error('Error fetching services:', error);
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (value) => {
    setFilters(prev => ({ ...prev, search: value }));
    setPagination(prev => ({ ...prev, current: 1 }));
  };

  const handleFilterChange = (key, value) => {
    setFilters(prev => ({ ...prev, [key]: value }));
    setPagination(prev => ({ ...prev, current: 1 }));
  };

  const handlePageChange = (page) => {
    setPagination(prev => ({ ...prev, current: page }));
  };

  const handleBookService = (service) => {
    dispatch(addToCart({
      id: service.id,
      name: service.name,
      price: service.price,
      image: service.image,
      type: 'service',
    }));
  };

  const categories = ['Makeup', 'Skincare', 'Hair Styling', 'Nail Art', 'Facial Treatment'];
  const priceRanges = [
    { label: 'Under $50', value: '0-50' },
    { label: '$50 - $100', value: '50-100' },
    { label: '$100 - $200', value: '100-200' },
    { label: 'Over $200', value: '200+' },
  ];

  const getStatusColor = (status) => {
    switch (status) {
      case 'available':
        return 'green';
      case 'limited':
        return 'orange';
      case 'unavailable':
        return 'red';
      default:
        return 'default';
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 py-8">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        {/* Header */}
        <div className="mb-8">
          <h1 className="text-3xl font-bold text-gray-900 mb-4">Our Services</h1>
          <p className="text-gray-600">Book professional beauty services tailored to your needs</p>
        </div>

        {/* Filters */}
        <div className="bg-white p-6 rounded-lg shadow-sm mb-8">
          <Row gutter={[16, 16]} align="middle">
            <Col xs={24} sm={12} md={6}>
              <Search
                placeholder="Search services..."
                onSearch={handleSearch}
                prefix={<SearchOutlined />}
                allowClear
              />
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Category"
                value={filters.category}
                onChange={(value) => handleFilterChange('category', value)}
                allowClear
                className="w-full"
              >
                {categories.map(category => (
                  <Option key={category} value={category}>{category}</Option>
                ))}
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Price Range"
                value={filters.priceRange}
                onChange={(value) => handleFilterChange('priceRange', value)}
                allowClear
                className="w-full"
              >
                {priceRanges.map(range => (
                  <Option key={range.value} value={range.value}>{range.label}</Option>
                ))}
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Sort by"
                value={filters.sortBy}
                onChange={(value) => handleFilterChange('sortBy', value)}
                className="w-full"
              >
                <Option value="name">Name</Option>
                <Option value="price">Price</Option>
                <Option value="duration">Duration</Option>
                <Option value="createdAt">Newest</Option>
              </Select>
            </Col>
            <Col xs={24} sm={12} md={4}>
              <Select
                placeholder="Order"
                value={filters.sortOrder}
                onChange={(value) => handleFilterChange('sortOrder', value)}
                className="w-full"
              >
                <Option value="asc">Ascending</Option>
                <Option value="desc">Descending</Option>
              </Select>
            </Col>
          </Row>
        </div>

        {/* Services Grid */}
        {loading ? (
          <div className="flex justify-center items-center h-64">
            <Spin size="large" />
          </div>
        ) : services.length === 0 ? (
          <Empty
            description="No services found"
            className="my-16"
          />
        ) : (
          <>
            <Row gutter={[24, 24]}>
              {services.map((service) => (
                <Col xs={24} sm={12} lg={8} xl={6} key={service.id}>
                  <Card
                    hoverable
                    cover={
                      <div className="relative">
                        <img
                          alt={service.name}
                          src={service.image || 'https://via.placeholder.com/300x200'}
                          className="h-48 object-cover"
                        />
                        <div className="absolute top-2 right-2">
                          <Tag color={getStatusColor(service.status || 'available')}>
                            {service.status || 'Available'}
                          </Tag>
                        </div>
                      </div>
                    }
                    actions={[
                      <Link to={`/services/${service.id}`} key="view">
                        <Button type="link">View Details</Button>
                      </Link>,
                      <Button
                        type="primary"
                        icon={<CalendarOutlined />}
                        onClick={() => handleBookService(service)}
                        className="bg-pink-600 border-pink-600"
                        key="book"
                      >
                        Book Now
                      </Button>,
                    ]}
                  >
                    <Meta
                      title={service.name}
                      description={
                        <div>
                          <p className="text-gray-600 mb-2 line-clamp-2">
                            {service.description}
                          </p>
                          <div className="flex justify-between items-center mb-2">
                            <span className="text-pink-600 font-bold text-lg">
                              ${service.price}
                            </span>
                            <div className="flex items-center text-gray-500">
                              <ClockCircleOutlined className="mr-1" />
                              <span className="text-sm">{service.duration} min</span>
                            </div>
                          </div>
                          <div className="flex justify-between items-center">
                            <div className="flex items-center">
                              <StarOutlined className="text-yellow-400 mr-1" />
                              <span className="text-sm text-gray-500">4.8</span>
                            </div>
                            {service.category && (
                              <Tag color="blue" className="text-xs">
                                {service.category}
                              </Tag>
                            )}
                          </div>
                        </div>
                      }
                    />
                  </Card>
                </Col>
              ))}
            </Row>

            {/* Pagination */}
            <div className="flex justify-center mt-8">
              <Pagination
                current={pagination.current}
                total={pagination.total}
                pageSize={pagination.pageSize}
                onChange={handlePageChange}
                showSizeChanger={false}
                showQuickJumper
                showTotal={(total, range) =>
                  `${range[0]}-${range[1]} of ${total} services`
                }
              />
            </div>
          </>
        )}

        {/* Call to Action */}
        <div className="mt-16 text-center bg-white p-8 rounded-lg shadow-sm">
          <h2 className="text-2xl font-bold text-gray-900 mb-4">
            Ready to Book Your Service?
          </h2>
          <p className="text-gray-600 mb-6">
            Contact us for custom packages or special requests
          </p>
          <div className="flex justify-center space-x-4">
            <Link to="/booking">
              <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
                Book Appointment
              </Button>
            </Link>
            <Link to="/contact">
              <Button size="large" className="border-gray-300">
                Contact Us
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ServiceListPage; 