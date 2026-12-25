
import {
    BrowserRouter,
    Routes,
    Route,
    Navigate
} from "react-router-dom";

import Layout from "./components/Layout/Layout";

import ProtectedRoute from "./pages/ProtectedRoutes";
import AdminRoute from "./pages/AdminRoutes";

// Authentication
import Login from "./pages/Login/Login";
import Register from "./pages/Login/Register";

// Dashboard
import Dashboard from "./pages/dashboard/dasboard";

// Suppliers
import Suppliers from "./pages/Suppliers/Suppliers";
import SupplierAdd from "./pages/Suppliers/form/SupplierForm";

// Purchase Bills
import SupplierBillAdd from "./pages/SupplierBill/form/SupplierBillForm";
import SupplierBill from "./pages/SupplierBill/SupplierBill";

// Categories
import Category from "./pages/Category/Category";
import AddCategory from "./pages/Category/add/AddCategory";

// Products
import Product from "./pages/Product/Product";
import ProductForm from "./pages/Product/add/ProductForm";

// Customers
import Customers from "./pages/customer/Customer";

// Business Settings
import BusinessSettings from "./pages/BusinessSettings/BusinessSettings";

// Sales Invoices
import SalesInvoice from "./pages/sales/salesInvoice/SalesInvoice";
import SalesInvoiceForm from "./pages/sales/salesform/SalesInvoiceForm";
import SalesInvoiceDetails from "./pages/sales/salesInvoiceDetails/SalesInvoiceDetails";

// Quotations
import Quotation from "./pages/quotation/quotations/quotations";
import CreateQuotation from "./pages/quotation/quotationform/quotationfrom";
import QuotationDetails from "./pages/quotation/quotationdetails/quotationdetails";

// Customer Payments
import CustomerPayments from "./pages/CustomerPayments/CustomerPayments";
import CustomerPaymentDetails from "./pages/CustomerPayments/CustomePaymentDetails";

// Sales Returns
import SalesReturns from "./pages/salesReturn/salesReturn";
import SalesReturnAdd from "./pages/salesReturn/salesReturnAdd";
import SalesReturnDetails from "./pages/salesReturn/salesReturnDetails";

// Sales Reports
import SalesReports from "./pages/report/salesReport/salesReport";

// Purchase Reports
import PurchaseReports from "./pages/report/purchasereport/purchaseReport";

// Payment Reports
import PaymentReports from "./pages/report/paymentreport/paymentReport";

// Expenses
import Expenses from "./pages/expense/expense";
import AddExpense from "./pages/expense/expenseAdd";
import ExpenseDetails from "./pages/expense/expenseDetails";


function App() {

    return (
        <BrowserRouter>

            <Routes>

                {/* PUBLIC ROUTES */}

                <Route
                    path="/login"
                    element={<Login />}
                />


                {/* PROTECTED ROUTES */}

                <Route element={<ProtectedRoute />}>

                    <Route element={<Layout />}>

                        {/* DASHBOARD */}

                        <Route
                            path="/home"
                            element={<Dashboard />}
                        />


                        {/* SUPPLIERS */}

                        <Route
                            path="/suppliers"
                            element={<Suppliers />}
                        />

                        <Route
                            path="/suppliers/add"
                            element={<SupplierAdd />}
                        />

                        <Route
                            path="/suppliers/:id"
                            element={<Suppliers />}
                        />


                        {/* PURCHASE BILLS */}

                        <Route
                            path="/supplier-bills"
                            element={<SupplierBill />}
                        />

                        <Route
                            path="/supplier-bills/add"
                            element={<SupplierBillAdd />}
                        />

                        <Route
                            path="/supplier-bills/:id"
                            element={<SupplierBill />}
                        />


                        {/* PURCHASE REPORTS */}

                        <Route
                            path="/reports/purchases"
                            element={<PurchaseReports />}
                        />


                        {/* CATEGORIES */}

                        <Route
                            path="/categories"
                            element={<Category />}
                        />

                        <Route
                            path="/categories/add"
                            element={<AddCategory />}
                        />

                        <Route
                            path="/categories/edit/:id"
                            element={<AddCategory />}
                        />


                        {/* PRODUCTS */}

                        <Route
                            path="/products"
                            element={<Product />}
                        />

                        <Route
                            path="/products/add"
                            element={<ProductForm />}
                        />

                        <Route
                            path="/products/edit/:id"
                            element={<ProductForm />}
                        />


                        {/* CUSTOMERS */}

                        <Route
                            path="/customers"
                            element={<Customers />}
                        />


                        {/* SALES INVOICES */}

                        <Route
                            path="/sales-invoices"
                            element={<SalesInvoice />}
                        />

                        <Route
                            path="/sales-invoices/create"
                            element={<SalesInvoiceForm />}
                        />

                        <Route
                            path="/sales-invoices/:invoiceId"
                            element={<SalesInvoiceDetails />}
                        />


                        {/* QUOTATIONS */}

                        <Route
                            path="/quotations"
                            element={<Quotation />}
                        />

                        <Route
                            path="/quotations/create"
                            element={<CreateQuotation />}
                        />

                        <Route
                            path="/quotations/edit/:quotationId"
                            element={<CreateQuotation />}
                        />

                        <Route
                            path="/quotations/:quotationId"
                            element={<QuotationDetails />}
                        />


                        {/* CUSTOMER PAYMENTS */}

                        <Route
                            path="/customer-payments"
                            element={<CustomerPayments />}
                        />

                        <Route
                            path="/customer-payments/add"
                            element={
                                <Navigate
                                    to="/sales-invoices"
                                    replace
                                />
                            }
                        />

                        <Route
                            path="/customer-payments/:paymentId"
                            element={<CustomerPaymentDetails />}
                        />


                        {/* SALES RETURNS */}

                        <Route
                            path="/sales-returns"
                            element={<SalesReturns />}
                        />

                        <Route
                            path="/sales-returns/add"
                            element={<SalesReturnAdd />}
                        />

                        <Route
                            path="/sales-returns/:returnId"
                            element={<SalesReturnDetails />}
                        />


                        {/* EXPENSES */}

                        <Route
                            path="/expenses"
                            element={<Expenses />}
                        />

                        <Route
                            path="/expenses/add"
                            element={<AddExpense />}
                        />

                        <Route
                            path="/expenses/edit/:id"
                            element={<AddExpense />}
                        />

                        <Route
                            path="/expenses/:id"
                            element={<ExpenseDetails />}
                        />


                        {/* SALES REPORTS */}

                        <Route
                            path="/reports/sales"
                            element={<SalesReports />}
                        />


                        {/* PAYMENT REPORTS */}

                        <Route
                            path="/reports/payments"
                            element={<PaymentReports />}
                        />


                        {/* BUSINESS SETTINGS */}

                        <Route
                            path="/business-settings"
                            element={<BusinessSettings />}
                        />


                        {/* ADMIN ONLY ROUTES */}

                        <Route element={<AdminRoute />}>

                            <Route
                                path="/register"
                                element={<Register />}
                            />

                        </Route>

                    </Route>

                </Route>


                {/* DEFAULT ROUTES */}

                <Route
                    path="/"
                    element={<Navigate to="/home" replace />}
                />

                <Route
                    path="*"
                    element={<Navigate to="/home" replace />}
                />

            </Routes>

        </BrowserRouter>
    );
}

export default App;
