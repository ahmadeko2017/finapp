import i18n from "i18next";
import { initReactI18next } from "react-i18next";

const resources = {
  id: {
    translation: {
      app: { name: "FinApp", subtitle: "Konsol Keuangan" },
      nav: {
        dashboard: "Dashboard",
        topup: "Top-up",
        transfer: "Transfer",
        transactions: "Mutasi",
        mfa: "MFA",
        admin: "Admin",
        audit: "Audit Log"
      },
      navbar: {
        searchPlaceholder: "Cari transaksi, pengguna...",
        logout: "Keluar"
      },
      auth: {
        loginTitle: "FinApp Login",
        loginButton: "Login",
        registerTitle: "Buat Akun Baru",
        registerButton: "Register",
        email: "Email",
        password: "Password",
        name: "Nama"
      },
      dashboard: {
        title: "Ringkasan Saldo",
        balanceLabel: "Saldo dompet Anda",
        loading: "Memuat saldo..."
      },
      topup: { title: "Top-up Saldo", amountLabel: "Nominal", submit: "Submit" },
      transfer: {
        title: "Transfer Antar Pengguna",
        helper: "Masukkan ID user tujuan dan nominal yang akan dikirim.",
        toUserId: "User ID Tujuan",
        amountLabel: "Nominal",
        submit: "Kirim"
      },
      transactions: {
        title: "Mutasi Transaksi",
        typeLabel: "Jenis",
        fromDate: "Dari tanggal",
        toDate: "Sampai tanggal",
        typeAll: "Semua",
        typeTopup: "Top-up",
        typeOut: "Transfer Keluar",
        typeIn: "Transfer Masuk",
        page: "Halaman"
      },
      admin: {
        usersTitle: "Manajemen Pengguna",
        loading: "Memuat data pengguna...",
        id: "ID",
        name: "Nama",
        email: "Email",
        role: "Role",
        status: "Status",
        createdAt: "Created At"
      },
      audit: { title: "Audit Logs", loading: "Memuat audit log..." },
      mfa: {
        title: "Two-Step Verification (TOTP)",
        subtitle: "Tambahkan lapisan keamanan ekstra pada akun Anda.",
        setupTitle: "Aktifkan MFA"
      },
      language: { id: "ID", en: "EN" }
    }
  },
  en: {
    translation: {
      app: { name: "FinApp", subtitle: "Finance Console" },
      nav: {
        dashboard: "Dashboard",
        topup: "Top-up",
        transfer: "Transfer",
        transactions: "Transactions",
        mfa: "MFA",
        admin: "Admin",
        audit: "Audit Log"
      },
      navbar: {
        searchPlaceholder: "Search transactions, users...",
        logout: "Logout"
      },
      auth: {
        loginTitle: "FinApp Login",
        loginButton: "Login",
        registerTitle: "Create New Account",
        registerButton: "Register",
        email: "Email",
        password: "Password",
        name: "Name"
      },
      dashboard: {
        title: "Balance Overview",
        balanceLabel: "Your wallet balance",
        loading: "Loading balance..."
      },
      topup: { title: "Top-up Balance", amountLabel: "Amount", submit: "Submit" },
      transfer: {
        title: "User-to-User Transfer",
        helper: "Enter target user ID and amount you want to send.",
        toUserId: "Target User ID",
        amountLabel: "Amount",
        submit: "Send"
      },
      transactions: {
        title: "Transaction History",
        typeLabel: "Type",
        fromDate: "From date",
        toDate: "To date",
        typeAll: "All",
        typeTopup: "Top-up",
        typeOut: "Transfer Out",
        typeIn: "Transfer In",
        page: "Page"
      },
      admin: {
        usersTitle: "User Management",
        loading: "Loading users...",
        id: "ID",
        name: "Name",
        email: "Email",
        role: "Role",
        status: "Status",
        createdAt: "Created At"
      },
      audit: { title: "Audit Logs", loading: "Loading audit logs..." },
      mfa: {
        title: "Two-Step Verification (TOTP)",
        subtitle: "Add an extra security layer to your account.",
        setupTitle: "Enable MFA"
      },
      language: { id: "ID", en: "EN" }
    }
  }
};

i18n.use(initReactI18next).init({
  resources,
  lng: "id",
  fallbackLng: "id",
  interpolation: { escapeValue: false }
});

export default i18n;
