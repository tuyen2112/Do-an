import React from 'react';
import { Outlet } from 'react-router-dom';
import Header from '../components/Header';
import Footer from '../components/Footer';
// import SidebarAdmin from '../components/SidebarAdmin';

const AdminLayout = () => (
  <div className="min-h-screen flex flex-col">
    <Header />
    <div className="flex flex-1">
      {/* <SidebarAdmin /> */}
      <main className="flex-1">
        <Outlet />
      </main>
    </div>
    <Footer />
  </div>
);

export default AdminLayout; 