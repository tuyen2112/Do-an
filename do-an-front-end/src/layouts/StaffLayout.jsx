import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from '../components/Header';
import Footer from '../components/Footer';
// import SidebarStaff from '../components/SidebarStaff';

const StaffLayout = () => (
  <div className="min-h-screen flex flex-col">
    <Header />
    <div className="flex flex-1">
      {/* <SidebarStaff /> */}
      <main className="flex-1">
        <Outlet />
      </main>
    </div>
    <Footer />
  </div>
);

export default StaffLayout; 