import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from '../components/Header';
import Footer from '../components/Footer';
// import SidebarCustomer from '../components/SidebarCustomer';

const CustomerLayout = () => (
  <div className="min-h-screen flex flex-col">
    <Header />
    <div className="flex flex-1">
      {/* <SidebarCustomer /> */}
      <main className="flex-1">
        <Outlet />
      </main>
    </div>
    <Footer />
  </div>
);

export default CustomerLayout; 