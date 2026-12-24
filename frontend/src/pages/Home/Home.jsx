
import styles from "./Home.module.css";

const summaryCards = [
  {
    title: "Total Sales",
    value: "₹1,25,000",
    change: "+12.5%",
    icon: "₹",
    color: "blue",
  },
  {
    title: "Total Purchases",
    value: "₹65,000",
    change: "+8.2%",
    icon: "📦",
    color: "purple",
  },
  {
    title: "Outstanding",
    value: "₹32,500",
    change: "Pending payments",
    icon: "◷",
    color: "orange",
  },
  {
    title: "Total Customers",
    value: "125",
    change: "Active customers",
    icon: "♙",
    color: "green",
  },
];

const recentInvoices = [
  {
    invoice: "VYLUX-26-27-583921",
    customer: "MAKKA HARDWARES",
    date: "21 Dec 2026",
    amount: "₹15,000",
    status: "PAID",
  },
  {
    invoice: "VYLUX-26-27-583922",
    customer: "STAR ELECTRICALS",
    date: "21 Dec 2026",
    amount: "₹8,500",
    status: "PARTIALLY PAID",
  },
  {
    invoice: "VYLUX-26-27-583923",
    customer: "AL AMEEN STORES",
    date: "20 Dec 2026",
    amount: "₹12,000",
    status: "UNPAID",
  },
];

function Home() {
  return (
    <div className={styles.dashboard}>

      {/* Header */}
      <div className={styles.pageHeader}>
        <div>
          <h1>Dashboard</h1>
          <p>Welcome back! Here's your business overview.</p>
        </div>

        <button className={styles.primaryButton}>
          + Create Invoice
        </button>
      </div>

      {/* Summary Cards */}
      <div className={styles.summaryGrid}>
        {summaryCards.map((card) => (
          <div className={styles.summaryCard} key={card.title}>
            <div className={styles.cardTop}>
              <span>{card.title}</span>
              <div className={`${styles.cardIcon} ${styles[card.color]}`}>
                {card.icon}
              </div>
            </div>

            <h2>{card.value}</h2>
            <p>{card.change}</p>
          </div>
        ))}
      </div>

      {/* Main Content */}
      <div className={styles.contentGrid}>

        {/* Recent Invoices */}
        <section className={styles.panel}>
          <div className={styles.panelHeader}>
            <h2>Recent Invoices</h2>
            <button className={styles.textButton}>View All</button>
          </div>

          <div className={styles.tableWrapper}>
            <table className={styles.invoiceTable}>
              <thead>
                <tr>
                  <th>Invoice</th>
                  <th>Customer</th>
                  <th>Date</th>
                  <th>Amount</th>
                  <th>Status</th>
                </tr>
              </thead>

              <tbody>
                {recentInvoices.map((invoice) => (
                  <tr key={invoice.invoice}>
                    <td>{invoice.invoice}</td>
                    <td>{invoice.customer}</td>
                    <td>{invoice.date}</td>
                    <td>{invoice.amount}</td>
                    <td>
                      <span
                        className={`${styles.status} ${
                          styles[invoice.status.toLowerCase().replace(" ", "")]
                        }`}
                      >
                        {invoice.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        {/* Quick Actions */}
        <section className={styles.panel}>
          <div className={styles.panelHeader}>
            <h2>Quick Actions</h2>
          </div>

          <div className={styles.quickActions}>
            <button>＋ Create Sales Invoice</button>
            <button>＋ Add Product</button>
            <button>＋ Add Customer</button>
            <button>＋ Add Supplier</button>
            <button>＋ Add Purchase Bill</button>
          </div>
        </section>

      </div>
    </div>
  );
}

export default Home;
