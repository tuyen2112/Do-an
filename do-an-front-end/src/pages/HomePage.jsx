import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Card, Button, Row, Col } from 'antd';
import { StarOutlined, ClockCircleOutlined, DollarOutlined } from '@ant-design/icons';
import productService from '../services/productService';
import serviceService from '../services/serviceService';

const { Meta } = Card;

const HomePage = () => {
  const [featuredServices, setFeaturedServices] = useState([]);
  const [hotProducts, setHotProducts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        // Fetch featured services (limit 4)
        const servicesResponse = await serviceService.getAllServices({ page: 0, size: 4 });
        setFeaturedServices(servicesResponse.content || []);

        // Fetch hot products (limit 6)
        const productsResponse = await productService.getAllProducts({ page: 0, size: 6 });
        setHotProducts(productsResponse.content || []);
      } catch (error) {
        console.error('Error fetching data:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, []);

  // Hero section configuration
  const heroContent = {
    title: 'Welcome to Beauty Salon',
    description: 'Discover our professional beauty services and premium products',
    image: 'https://images.unsplash.com/photo-1560472354-b33ff0c44a43?ixlib=rb-4.0.3',
    buttonText: 'Explore Services',
    buttonLink: '/services'
  };

  return (
    <div className="min-h-screen">
      {/* Hero Section */}
      <section className="mb-16">
        <div
          className="h-96 bg-cover bg-center bg-no-repeat flex items-center justify-center relative"
          style={{ backgroundImage: `url(${heroContent.image})` }}
        >
          <div className="absolute inset-0 bg-black bg-opacity-40"></div>
          <div className="relative z-10 text-center text-white px-4">
            <h1 className="text-4xl md:text-6xl font-bold mb-4">{heroContent.title}</h1>
            <p className="text-xl mb-8 max-w-2xl mx-auto">{heroContent.description}</p>
            <Link to={heroContent.buttonLink}>
              <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
                {heroContent.buttonText}
              </Button>
            </Link>
          </div>
        </div>
      </section>

      {/* Featured Services */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mb-16">
        <div className="text-center mb-12">
          <h2 className="text-3xl font-bold text-gray-900 mb-4">Featured Services</h2>
          <p className="text-gray-600 max-w-2xl mx-auto">
            Discover our most popular beauty services, designed to enhance your natural beauty
          </p>
        </div>

        <Row gutter={[24, 24]} justify="center">
          {featuredServices.map((service) => (
            <Col xs={24} sm={12} lg={6} key={service.id}>
              <Card
                hoverable
                cover={
                  <img
                    alt={service.name}
                    src={service.image || 'https://via.placeholder.com/300x200'}
                    className="h-48 object-cover"
                  />
                }
                actions={[
                  <Link to={`/services/${service.id}`} key="view">
                    <Button type="link">View Details</Button>
                  </Link>,
                  <Link to="/booking" key="book">
                    <Button type="primary" className="bg-pink-600 border-pink-600">
                      Book Now
                    </Button>
                  </Link>,
                ]}
              >
                <Meta
                  title={service.name}
                  description={
                    <div>
                      <p className="text-gray-600 mb-2">{service.description}</p>
                      <div className="flex justify-between items-center">
                        <span className="text-pink-600 font-bold text-lg">
                          ${service.price}
                        </span>
                        <span className="text-gray-500 text-sm">
                          <ClockCircleOutlined /> {service.duration} min
                        </span>
                      </div>
                    </div>
                  }
                />
              </Card>
            </Col>
          ))}
        </Row>

        <div className="text-center mt-8">
          <Link to="/services">
            <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
              View All Services
            </Button>
          </Link>
        </div>
      </section>

      {/* Hot Products */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 mb-16">
        <div className="text-center mb-12">
          <h2 className="text-3xl font-bold text-gray-900 mb-4">Hot Products</h2>
          <p className="text-gray-600 max-w-2xl mx-auto">
            Explore our collection of premium beauty products from top brands
          </p>
        </div>

        <Row gutter={[24, 24]} justify="center">
          {hotProducts.map((product) => (
            <Col xs={24} sm={12} lg={8} xl={6} key={product.id}>
              <Card
                hoverable
                cover={
                  <img
                    alt={product.name}
                    src={product.image || 'https://via.placeholder.com/300x300'}
                    className="h-64 object-cover"
                  />
                }
                actions={[
                  <Link to={`/products/${product.id}`} key="view">
                    <Button type="link">View Details</Button>
                  </Link>,
                  <Button type="primary" className="bg-pink-600 border-pink-600">
                    Add to Cart
                  </Button>,
                ]}
              >
                <Meta
                  title={product.name}
                  description={
                    <div>
                      <p className="text-gray-600 mb-2 line-clamp-2">{product.description}</p>
                      <div className="flex justify-between items-center">
                        <span className="text-pink-600 font-bold text-lg">
                          ${product.price}
                        </span>
                        <div className="flex items-center">
                          <StarOutlined className="text-yellow-400 mr-1" />
                          <span className="text-sm text-gray-500">4.5</span>
                        </div>
                      </div>
                    </div>
                  }
                />
              </Card>
            </Col>
          ))}
        </Row>

        <div className="text-center mt-8">
          <Link to="/products">
            <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
              Shop All Products
            </Button>
          </Link>
        </div>
      </section>

      {/* About Section */}
      <section className="bg-gray-50 py-16">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
            <div>
              <h2 className="text-3xl font-bold text-gray-900 mb-6">About Beauty Salon</h2>
              <p className="text-gray-600 mb-6">
                We are passionate about helping you look and feel your best. With years of experience
                and a commitment to excellence, our team of skilled professionals provides personalized
                beauty services tailored to your unique needs.
              </p>
              <p className="text-gray-600 mb-8">
                From makeup application to skincare treatments, we use only the highest quality
                products and latest techniques to ensure you receive the best possible results.
              </p>
              <Link to="/about">
                <Button type="primary" size="large" className="bg-pink-600 border-pink-600">
                  Learn More About Us
                </Button>
              </Link>
            </div>
            <div>
              <img
                src="https://images.unsplash.com/photo-1560472354-b33ff0c44a43?ixlib=rb-4.0.3&ixid=M3wxMjA3fDB8MHxwaG90by1wYWdlfHx8fGVufDB8fHx8fA%3D%3D&auto=format&fit=crop&w=2126&q=80"
                alt="Beauty Salon"
                className="rounded-lg shadow-lg"
              />
            </div>
          </div>
        </div>
      </section>
    </div>
  );
};

export default HomePage; 