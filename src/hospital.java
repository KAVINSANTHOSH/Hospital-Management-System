import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.sql.*;

public class hospital extends HttpServlet {

    private static final long serialVersionUID = 1L;

    public Connection getConnection() throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/hospital_db",
                "<your_username>",
                "<your_password>");
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        doPost(req, res);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {

        res.setContentType("text/html;charset=UTF-8");
        String action = req.getParameter("action");

        try {
            switch (action) {

                case "patientLogin":
                    patientLogin(req, res);
                    break;
                case "patientSignUp":
                    patientSignUp(req, res);
                    break;
                case "loadDoctors":
                    loadDoctors(req, res);
                    break;
                case "bookAppointment":
                    bookAppointment(req, res);
                    break;
                case "viewReports":
                    viewReports(req, res);
                    break;

                case "doctorLogin":
                    doctorLogin(req, res);
                    break;
                case "doctorSignUp":
                    doctorSignUp(req, res);
                    break;
                case "viewApproved":
                    viewApproved(req, res);
                    break;
                case "loadPrescriptionForm":
                    loadPrescriptionForm(req, res);
                    break;
                case "addPrescription":
                    addPrescription(req, res);
                    break;

                case "adminLogin":
                    adminLogin(req, res);
                    break;
                case "addPatientForm":
                    addPatientForm(req, res);
                    break;
                case "addPatient":
                    addPatient(req, res);
                    break;
                case "addDoctorForm":
                    addDoctorForm(req, res);
                    break;
                case "addDoctor":
                    addDoctor(req, res);
                    break;
                case "viewRequests":
                    viewRequests(req, res);
                    break;
                case "approve":
                    approve(req, res);
                    break;
                case "reject":
                    reject(req, res);
                    break;
                case "managePatients":
                    managePatients(req, res);
                    break;
                case "setInOut":
                    setInOut(req, res);
                    break;

                case "logout":
                    logout(req, res);
                    break;

                default:
                    res.getWriter().println("❌ Invalid Action");
            }
        } catch (Exception e) {
            e.printStackTrace();
            res.getWriter().println("❌ Error: " + e.getMessage());
        }
    }

    // ================= PATIENT SIGN UP =================
    private void patientSignUp(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String name = req.getParameter("name");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (!password.equals(confirm)) {
            res.getWriter().println("❌ Passwords don't match!<br><a href='hoppatientssignup.html'>← Go Back</a>");
            return;
        }

        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement("INSERT INTO patients(name,password) VALUES(?,?)");
            ps.setString(1, name);
            ps.setString(2, password);
            ps.executeUpdate();

            res.getWriter().println(
                    "✅ Account Created! Redirecting...<br><a href='hoppatientslogin.html'>Click here to Login</a>");
            res.setHeader("Refresh", "2; URL=hoppatientslogin.html");

        } catch (Exception e) {
            res.getWriter().println("❌ Username already exists!<br><a href='hoppatientssignup.html'>← Go Back</a>");
        }
    }

    // ================= PATIENT LOGIN =================
    private void patientLogin(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String name = req.getParameter("name");
        String password = req.getParameter("password");

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM patients WHERE name=? AND password=?");
        ps.setString(1, name);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            HttpSession session = req.getSession();
            session.setAttribute("user", name);
            session.setAttribute("role", "patient");
            res.sendRedirect("hoppatientsdashboard.html");
        } else {
            res.getWriter().println("❌ Invalid Login<br><a href='hoppatientslogin.html'>← Go Back</a>");
        }
    }

    // ================= LOAD DOCTORS =================
    private void loadDoctors(HttpServletRequest req, HttpServletResponse res) throws Exception {

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT name FROM doctors");
        ResultSet rs = ps.executeQuery();

        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Book Appointment</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); max-width: 500px; }");
        out.println("h2 { color: #333; margin-bottom: 20px; }");
        out.println("form { display: flex; flex-direction: column; gap: 15px; }");
        out.println("select, button { padding: 12px; font-size: 1em; border: 2px solid #e0e0e0; border-radius: 5px; }");
        out.println("select:focus { outline: none; border-color: #f5576c; }");
        out.println(
                "button { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; border: none; cursor: pointer; font-weight: bold; }");
        out.println("button:hover { transform: scale(1.02); }");
        out.println(".link { text-align: center; margin-top: 20px; }");
        out.println(".link a { color: #f5576c; text-decoration: none; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println(
                "<nav style='background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between;'>");
        out.println("<h3 style='margin: 0;'>📅 Book Appointment</h3>");
        out.println("<a href='hospital?action=logout' style='color: white; text-decoration: none;'>Logout</a>");
        out.println("</nav>");
        out.println("<form action='hospital' method='post'>");
        out.println("<input type='hidden' name='action' value='bookAppointment'/>");
        out.println("<label style='font-weight: bold; color: #333;'>Select a Doctor:</label>");
        out.println("<select name='doctor' required>");
        out.println("<option value=''>-- Choose a doctor --</option>");

        while (rs.next()) {
            out.println("<option>" + rs.getString("name") + "</option>");
        }

        out.println("</select>");
        out.println("<button type='submit'>📅 Book Appointment</button>");
        out.println("</form>");
        out.println("<div class='link'><a href='hoppatientsdashboard.html'>← Back to Dashboard</a></div>");
        out.println("</div></body></html>");
    }

    // ================= BOOK APPOINTMENT =================
    private void bookAppointment(HttpServletRequest req, HttpServletResponse res) throws Exception {

        HttpSession session = req.getSession(false);
        String patient = (String) session.getAttribute("user");

        String doctor = req.getParameter("doctor");

        Connection con = getConnection();

        PreparedStatement chk = con.prepareStatement("SELECT * FROM doctors WHERE name=?");
        chk.setString(1, doctor);
        ResultSet r = chk.executeQuery();

        if (!r.next()) {
            res.getWriter().println("❌ Doctor not found");
            return;
        }

        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO appointments(patient,doctor,status) VALUES(?,?,?)");
        ps.setString(1, patient);
        ps.setString(2, doctor);
        ps.setString(3, "PENDING");

        ps.executeUpdate();

        PrintWriter out = res.getWriter();
        out.println("<html><head><title>Success</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); text-align: center; }");
        out.println("h2 { color: #2ecc71; margin-bottom: 20px; }");
        out.println("a { color: #2ecc71; text-decoration: none; font-weight: bold; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println("<h2>✅ Appointment Sent to Admin for Approval!</h2>");
        out.println("<p>Doctor: " + doctor + "</p>");
        out.println("<p>Status: PENDING</p>");
        out.println("<br><a href='hoppatientsdashboard.html'>← Back to Dashboard</a>");
        out.println("</div></body></html>");
    }

    // ================= VIEW REPORT =================
    private void viewReports(HttpServletRequest req, HttpServletResponse res) throws Exception {

        HttpSession session = req.getSession(false);
        String user = (String) session.getAttribute("user");

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM prescriptions WHERE patient=?");
        ps.setString(1, user);

        ResultSet rs = ps.executeQuery();
        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Prescriptions</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', sans-serif; background: #f5f5f5; padding: 20px; }");
        out.println(
                "nav { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between; }");
        out.println(".container { max-width: 800px; margin: 0 auto; }");
        out.println(
                ".prescription { background: white; padding: 20px; margin: 15px 0; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); border-left: 5px solid #f5576c; }");
        out.println("h3 { color: #f5576c; }");
        out.println(
                ".no-data { background: white; padding: 30px; text-align: center; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }");
        out.println("a { color: #f5576c; text-decoration: none; font-weight: bold; }");
        out.println("</style></head><body>");
        out.println("<nav><h3>💊 Prescriptions</h3><a href='hospital?action=logout'>Logout</a></nav>");
        out.println("<div class='container'>");

        boolean hasRecords = false;
        while (rs.next()) {
            hasRecords = true;
            out.println("<div class='prescription'>");
            out.println("<h3>Prescription Details</h3>");
            out.println("<p><strong>Medicine:</strong> " + rs.getString("medicine") + "</p>");
            out.println("<p><strong>Notes:</strong> " + rs.getString("notes") + "</p>");
            out.println("</div>");
        }

        if (!hasRecords) {
            out.println("<div class='no-data'>");
            out.println("<h3>📋 No Prescriptions Yet</h3>");
            out.println("<p>You don't have any prescriptions assigned by doctors.</p>");
            out.println("</div>");
        }

        out.println(
                "<div style='text-align: center; margin-top: 20px;'><a href='hoppatientsdashboard.html'>← Back to Dashboard</a></div>");
        out.println("</div></body></html>");
    }

    // ================= DOCTOR SIGN UP =================
    private void doctorSignUp(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String name = req.getParameter("name");
        String password = req.getParameter("password");
        String confirm = req.getParameter("confirm");

        if (!password.equals(confirm)) {
            res.getWriter().println("❌ Passwords don't match!<br><a href='hopdoctorsignup.html'>← Go Back</a>");
            return;
        }

        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement("INSERT INTO doctors(name,password) VALUES(?,?)");
            ps.setString(1, name);
            ps.setString(2, password);
            ps.executeUpdate();

            res.getWriter().println(
                    "✅ Doctor Account Created! Redirecting...<br><a href='hopdoctorlogin.html'>Click here to Login</a>");
            res.setHeader("Refresh", "2; URL=hopdoctorlogin.html");

        } catch (Exception e) {
            res.getWriter().println("❌ Doctor name already exists!<br><a href='hopdoctorsignup.html'>← Go Back</a>");
        }
    }

    // ================= DOCTOR LOGIN =================
    private void doctorLogin(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String name = req.getParameter("name");
        String pass = req.getParameter("password");

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement("SELECT * FROM doctors WHERE name=? AND password=?");
        ps.setString(1, name);
        ps.setString(2, pass);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {
            HttpSession session = req.getSession();
            session.setAttribute("user", name);
            session.setAttribute("role", "doctor");
            res.sendRedirect("hopdoctordashboard.html");
        } else {
            res.getWriter().println("❌ Invalid Doctor Login<br><a href='hopdoctorlogin.html'>← Go Back</a>");
        }
    }

    // ================= VIEW APPROVED =================
    private void viewApproved(HttpServletRequest req, HttpServletResponse res) throws Exception {

        HttpSession session = req.getSession(false);
        String doctor = (String) session.getAttribute("user");

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM appointments WHERE doctor=? AND status='APPROVED'");
        ps.setString(1, doctor);

        ResultSet rs = ps.executeQuery();
        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Approved Patients</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', sans-serif; background: #f5f5f5; padding: 20px; }");
        out.println(
                "nav { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between; }");
        out.println(".container { max-width: 800px; margin: 0 auto; }");
        out.println(
                ".patient-card { background: white; padding: 20px; margin: 15px 0; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); border-left: 5px solid #00f2fe; display: flex; justify-content: space-between; align-items: center; }");
        out.println(".patient-name { font-weight: bold; color: #333; }");
        out.println(
                "a { color: white; text-decoration: none; padding: 8px 15px; border-radius: 5px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }");
        out.println("a:hover { opacity: 0.9; }");
        out.println(
                ".no-data { background: white; padding: 30px; text-align: center; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }");
        out.println("</style></head><body>");
        out.println("<nav><h3>✅ Approved Patients</h3><a href='hospital?action=logout'>Logout</a></nav>");
        out.println("<div class='container'>");

        boolean hasRecords = false;
        while (rs.next()) {
            hasRecords = true;
            String patient = rs.getString("patient");
            out.println("<div class='patient-card'>");
            out.println("<span class='patient-name'>👤 " + patient + "</span>");
            out.println(
                    "<a href='hospital?action=loadPrescriptionForm&patient=" + patient + "'>💊 Add Prescription</a>");
            out.println("</div>");
        }

        if (!hasRecords) {
            out.println(
                    "<div class='no-data'><h3>No Approved Patients</h3><p>Wait for admin to approve patient appointments.</p></div>");
        }

        out.println(
                "<div style='text-align: center; margin-top: 20px;'><a href='hopdoctordashboard.html'>← Back to Dashboard</a></div>");
        out.println("</div></body></html>");
    }

    // ================= LOAD PRESCRIPTION FORM =================
    private void loadPrescriptionForm(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String patient = req.getParameter("patient");

        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Add Prescription</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); max-width: 500px; }");
        out.println("h2 { color: #333; margin-bottom: 20px; }");
        out.println("form { display: flex; flex-direction: column; gap: 15px; }");
        out.println("label { color: #333; font-weight: 600; }");
        out.println(
                "input, textarea { padding: 12px; border: 2px solid #e0e0e0; border-radius: 5px; font-size: 1em; }");
        out.println("input:focus, textarea:focus { outline: none; border-color: #00f2fe; }");
        out.println(
                "button { padding: 12px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: white; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }");
        out.println("button:hover { transform: scale(1.02); }");
        out.println(".link { text-align: center; margin-top: 20px; }");
        out.println(".link a { color: #00f2fe; text-decoration: none; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println("<h2>💊 Add Prescription</h2>");
        out.println("<form action='hospital' method='post'>");
        out.println("<input type='hidden' name='action' value='addPrescription'/>");
        out.println("<input type='hidden' name='patient' value='" + patient + "'/>");
        out.println("<p style='color: #666; margin-bottom: 20px;'><strong>Patient:</strong> " + patient + "</p>");
        out.println("<label>Medicine Name:</label>");
        out.println("<input type='text' name='medicine' required placeholder='Enter medicine name'/>");
        out.println("<label>Notes & Instructions:</label>");
        out.println(
                "<textarea name='notes' rows='4' required placeholder='Enter dosage, instructions, etc.'></textarea>");
        out.println("<button type='submit'>✅ Add Prescription</button>");
        out.println("</form>");
        out.println("<div class='link'><a href='hospital?action=viewApproved'>← Back to Patients</a></div>");
        out.println("</div></body></html>");
    }

    // ================= ADD PRESCRIPTION =================
    private void addPrescription(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String patient = req.getParameter("patient");

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "INSERT INTO prescriptions(patient,medicine,notes) VALUES(?,?,?)");

        ps.setString(1, patient);
        ps.setString(2, req.getParameter("medicine"));
        ps.setString(3, req.getParameter("notes"));

        ps.executeUpdate();

        PrintWriter out = res.getWriter();
        out.println("<html><head><title>Success</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); text-align: center; }");
        out.println("h2 { color: #2ecc71; }");
        out.println("a { color: #2ecc71; text-decoration: none; font-weight: bold; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println("<h2>✅ Prescription Added Successfully!</h2>");
        out.println("<p>Patient: " + patient + "</p>");
        out.println("<br><a href='hospital?action=viewApproved'>← Back to Patients</a>");
        out.println("</div></body></html>");
    }

    // ================= ADMIN LOGIN =================
    private void adminLogin(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String u = req.getParameter("username");
        String p = req.getParameter("password");

        if (u.equals("admin") && p.equals("admin@123")) {
            HttpSession session = req.getSession();
            session.setAttribute("role", "admin");
            res.sendRedirect("hopadmindashboard.html");
        } else {
            res.getWriter().println("❌ Invalid Admin Credentials<br><a href='hopadminlogin.html'>← Go Back</a>");
        }
    }

    // ================= ADD PATIENT FORM =================
    private void addPatientForm(HttpServletRequest req, HttpServletResponse res) throws Exception {

        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Add Patient</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); max-width: 500px; }");
        out.println("h2 { color: #333; margin-bottom: 20px; }");
        out.println("form { display: flex; flex-direction: column; gap: 15px; }");
        out.println("label { color: #333; font-weight: 600; }");
        out.println("input { padding: 12px; border: 2px solid #e0e0e0; border-radius: 5px; font-size: 1em; }");
        out.println("input:focus { outline: none; border-color: #f5576c; }");
        out.println(
                "button { padding: 12px; background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); color: white; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }");
        out.println("button:hover { transform: scale(1.02); }");
        out.println(".link { text-align: center; margin-top: 20px; }");
        out.println(".link a { color: #f5576c; text-decoration: none; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println(
                "<nav style='background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between;'>");
        out.println("<h3 style='margin: 0;'>➕ Add Patient</h3>");
        out.println("<a href='hopadmindashboard.html' style='color: white; text-decoration: none;'>Dashboard</a>");
        out.println("</nav>");
        out.println("<form action='hospital' method='post'>");
        out.println("<input type='hidden' name='action' value='addPatient'/>");
        out.println("<label>Patient Username:</label>");
        out.println("<input type='text' name='username' required placeholder='Enter unique username'/>");
        out.println("<label>Password:</label>");
        out.println("<input type='password' name='password' required placeholder='Enter password'/>");
        out.println("<button type='submit'>✅ Add Patient</button>");
        out.println("</form>");
        out.println("<div class='link'><a href='hopadmindashboard.html'>← Back</a></div>");
        out.println("</div></body></html>");
    }

    // ================= ADD PATIENT =================
    private void addPatient(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement("INSERT INTO patients(name,password) VALUES(?,?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.executeUpdate();

            PrintWriter out = res.getWriter();
            out.println("<html><head><title>Success</title>");
            out.println("<style>");
            out.println(
                    "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
            out.println(
                    ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); text-align: center; }");
            out.println("h2 { color: #2ecc71; }");
            out.println("a { color: #2ecc71; text-decoration: none; font-weight: bold; }");
            out.println("</style></head><body>");
            out.println("<div class='container'>");
            out.println("<h2>✅ Patient Added Successfully!</h2>");
            out.println("<p><strong>Username:</strong> " + username + "</p>");
            out.println("<p style='color: #666; font-size: 0.9em;'>Patient can now login with these credentials</p>");
            out.println(
                    "<br><a href='hospital?action=addPatientForm'>➕ Add Another</a> | <a href='hopadmindashboard.html'>← Dashboard</a>");
            out.println("</div></body></html>");

        } catch (Exception e) {
            res.getWriter().println(
                    "❌ Error: Username already exists!<br><a href='hospital?action=addPatientForm'>← Go Back</a>");
        }
    }

    // ================= ADD DOCTOR FORM =================
    private void addDoctorForm(HttpServletRequest req, HttpServletResponse res) throws Exception {

        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Add Doctor</title>");
        out.println("<style>");
        out.println(
                "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
        out.println(
                ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); max-width: 500px; }");
        out.println("h2 { color: #333; margin-bottom: 20px; }");
        out.println("form { display: flex; flex-direction: column; gap: 15px; }");
        out.println("label { color: #333; font-weight: 600; }");
        out.println("input { padding: 12px; border: 2px solid #e0e0e0; border-radius: 5px; font-size: 1em; }");
        out.println("input:focus { outline: none; border-color: #00f2fe; }");
        out.println(
                "button { padding: 12px; background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); color: white; border: none; border-radius: 5px; font-weight: bold; cursor: pointer; }");
        out.println("button:hover { transform: scale(1.02); }");
        out.println(".link { text-align: center; margin-top: 20px; }");
        out.println(".link a { color: #00f2fe; text-decoration: none; }");
        out.println("</style></head><body>");
        out.println("<div class='container'>");
        out.println(
                "<nav style='background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between;'>");
        out.println("<h3 style='margin: 0;'>➕ Add Doctor</h3>");
        out.println("<a href='hopadmindashboard.html' style='color: white; text-decoration: none;'>Dashboard</a>");
        out.println("</nav>");
        out.println("<form action='hospital' method='post'>");
        out.println("<input type='hidden' name='action' value='addDoctor'/>");
        out.println("<label>Doctor Name:</label>");
        out.println("<input type='text' name='docname' required placeholder='Enter doctor name'/>");
        out.println("<label>Password:</label>");
        out.println("<input type='password' name='password' required placeholder='Enter password'/>");
        out.println("<button type='submit'>✅ Add Doctor</button>");
        out.println("</form>");
        out.println("<div class='link'><a href='hopadmindashboard.html'>← Back</a></div>");
        out.println("</div></body></html>");
    }

    // ================= ADD DOCTOR =================
    private void addDoctor(HttpServletRequest req, HttpServletResponse res) throws Exception {

        String docname = req.getParameter("docname");
        String password = req.getParameter("password");

        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement("INSERT INTO doctors(name,password) VALUES(?,?)");
            ps.setString(1, docname);
            ps.setString(2, password);
            ps.executeUpdate();

            PrintWriter out = res.getWriter();
            out.println("<html><head><title>Success</title>");
            out.println("<style>");
            out.println(
                    "body { font-family: 'Segoe UI', sans-serif; background: linear-gradient(135deg, #2ecc71 0%, #27ae60 100%); min-height: 100vh; display: flex; align-items: center; justify-content: center; }");
            out.println(
                    ".container { background: white; padding: 40px; border-radius: 10px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); text-align: center; }");
            out.println("h2 { color: #2ecc71; }");
            out.println("a { color: #2ecc71; text-decoration: none; font-weight: bold; }");
            out.println("</style></head><body>");
            out.println("<div class='container'>");
            out.println("<h2>✅ Doctor Added Successfully!</h2>");
            out.println("<p><strong>Doctor Name:</strong> " + docname + "</p>");
            out.println("<p style='color: #666; font-size: 0.9em;'>Doctor can now login with these credentials</p>");
            out.println(
                    "<br><a href='hospital?action=addDoctorForm'>➕ Add Another</a> | <a href='hopadmindashboard.html'>← Dashboard</a>");
            out.println("</div></body></html>");

        } catch (Exception e) {
            res.getWriter().println(
                    "❌ Error: Doctor name already exists!<br><a href='hospital?action=addDoctorForm'>← Go Back</a>");
        }
    }

    // ================= VIEW REQUESTS =================
    private void viewRequests(HttpServletRequest req, HttpServletResponse res) throws Exception {

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM appointments WHERE status='PENDING'");

        ResultSet rs = ps.executeQuery();
        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Appointment Requests</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', sans-serif; background: #f5f5f5; padding: 20px; }");
        out.println(
                "nav { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between; }");
        out.println(".container { max-width: 800px; margin: 0 auto; }");
        out.println(
                ".request { background: white; padding: 20px; margin: 15px 0; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }");
        out.println(
                ".request-row { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }");
        out.println(".patient-info { font-weight: bold; color: #333; }");
        out.println(".actions { display: flex; gap: 10px; }");
        out.println(
                ".btn { padding: 8px 15px; border-radius: 5px; text-decoration: none; color: white; font-weight: bold; }");
        out.println(".approve { background: #2ecc71; }");
        out.println(".reject { background: #e74c3c; }");
        out.println(".no-data { background: white; padding: 30px; text-align: center; border-radius: 5px; }");
        out.println("</style></head><body>");
        out.println("<nav><h3>📋 Appointment Requests</h3><a href='hospital?action=logout'>Logout</a></nav>");
        out.println("<div class='container'>");

        boolean hasRecords = false;
        while (rs.next()) {
            hasRecords = true;
            int id = rs.getInt("id");
            String patient = rs.getString("patient");
            String doctor = rs.getString("doctor");

            out.println("<div class='request'>");
            out.println("<div class='request-row'>");
            out.println("<div class='patient-info'>👤 " + patient + " → 👨‍⚕️ " + doctor + "</div>");
            out.println("<div class='actions'>");
            out.println("<a href='hospital?action=approve&id=" + id + "' class='btn approve'>✅ Approve</a>");
            out.println("<a href='hospital?action=reject&id=" + id + "' class='btn reject'>❌ Reject</a>");
            out.println("</div>");
            out.println("</div>");
            out.println("</div>");
        }

        if (!hasRecords) {
            out.println(
                    "<div class='no-data'><h3>✅ No Pending Requests</h3><p>All appointment requests have been processed.</p></div>");
        }

        out.println(
                "<div style='text-align: center; margin-top: 20px;'><a href='hopadmindashboard.html' style='color: #fa709a; text-decoration: none; font-weight: bold;'>← Back to Dashboard</a></div>");
        out.println("</div></body></html>");
    }

    // ================= APPROVE =================
    private void approve(HttpServletRequest req, HttpServletResponse res) throws Exception {

        int id = Integer.parseInt(req.getParameter("id"));

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "UPDATE appointments SET status='APPROVED' WHERE id=?");
        ps.setInt(1, id);
        ps.executeUpdate();

        res.sendRedirect("hospital?action=viewRequests");
    }

    // ================= REJECT =================
    private void reject(HttpServletRequest req, HttpServletResponse res) throws Exception {

        int id = Integer.parseInt(req.getParameter("id"));

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "UPDATE appointments SET status='REJECTED' WHERE id=?");
        ps.setInt(1, id);
        ps.executeUpdate();

        res.sendRedirect("hospital?action=viewRequests");
    }

    // ================= MANAGE PATIENTS =================
    private void managePatients(HttpServletRequest req, HttpServletResponse res) throws Exception {

        Connection con = getConnection();
        PreparedStatement ps = con
                .prepareStatement("SELECT * FROM appointments WHERE status='APPROVED' OR status='REJECTED'");

        ResultSet rs = ps.executeQuery();
        PrintWriter out = res.getWriter();

        out.println("<html><head><title>Manage Patients</title>");
        out.println("<style>");
        out.println("body { font-family: 'Segoe UI', sans-serif; background: #f5f5f5; padding: 20px; }");
        out.println(
                "nav { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); padding: 15px; color: white; border-radius: 5px; margin-bottom: 20px; display: flex; justify-content: space-between; }");
        out.println(".container { max-width: 900px; margin: 0 auto; }");
        out.println(
                ".patient { background: white; padding: 20px; margin: 15px 0; border-radius: 5px; box-shadow: 0 5px 15px rgba(0,0,0,0.1); }");
        out.println(
                ".patient-row { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 15px; }");
        out.println(".status { padding: 5px 15px; border-radius: 20px; font-weight: bold; }");
        out.println(".status-in { background: #2ecc71; color: white; }");
        out.println(".status-out { background: #e74c3c; color: white; }");
        out.println(
                ".btn { padding: 8px 15px; margin: 0 5px; border-radius: 5px; text-decoration: none; color: white; font-weight: bold; cursor: pointer; border: none; }");
        out.println(".btn-in { background: #2ecc71; }");
        out.println(".btn-out { background: #e74c3c; }");
        out.println(".btn-in:hover { opacity: 0.9; }");
        out.println(".btn-out:hover { opacity: 0.9; }");
        out.println(".no-data { background: white; padding: 30px; text-align: center; }");
        out.println(".notes-section { margin-top: 10px; padding-top: 10px; border-top: 1px solid #eee; }");
        out.println(".notes-label { color: #666; font-size: 0.9em; font-weight: bold; }");
        out.println(
                ".notes-display { background: #f9f9f9; padding: 10px; border-radius: 3px; margin-top: 5px; color: #666; font-size: 0.9em; }");
        out.println(
                "input[type='text'] { flex: 1; padding: 8px; border: 1px solid #ddd; border-radius: 3px; font-size: 0.9em; }");
        out.println("</style>");
        out.println("<script>");
        out.println("function toggleNotesForm(id) {");
        out.println("  var form = document.getElementById('form-' + id);");
        out.println("  if(form.style.display === 'none') {");
        out.println("    form.style.display = 'block';");
        out.println("  } else {");
        out.println("    form.style.display = 'none';");
        out.println("  }");
        out.println("}");
        out.println("</script>");
        out.println("</head><body>");
        out.println("<nav><h3>👥 Manage Patients</h3><a href='hospital?action=logout'>Logout</a></nav>");
        out.println("<div class='container'>");

        boolean hasRecords = false;
        while (rs.next()) {
            hasRecords = true;
            int id = rs.getInt("id");
            String patient = rs.getString("patient");
            String io = rs.getString("in_out");
            String notes = rs.getString("notes");
            if (io == null)
                io = "OUT";
            if (notes == null)
                notes = "";

            String statusClass = "OUT".equals(io) ? "status-out" : "status-in";

            out.println("<div class='patient'>");
            out.println("<div class='patient-row'>");
            out.println("<div style='flex: 1;'>");
            out.println("<span>👤 " + patient + " - <span class='status " + statusClass + "'>" + io + "</span></span>");

            if (!notes.isEmpty()) {
                out.println("<div class='notes-section'>");
                out.println("<div class='notes-label'>📝 Doctor's Notes:</div>");
                out.println("<div class='notes-display'>" + notes + "</div>");
                out.println("</div>");
            }

            out.println("</div>");
            out.println("<div>");
            out.println("<button class='btn btn-in' onclick=\"document.getElementById('form-" + id
                    + "-in').style.display='block'\">✅ Check IN</button>");
            out.println("<button class='btn btn-out' onclick=\"document.getElementById('form-" + id
                    + "-out').style.display='block'\">❌ Check OUT</button>");
            out.println("</div>");
            out.println("</div>");

            // Check IN Form
            out.println("<div id='form-" + id
                    + "-in' style='display:none; margin-top: 10px; background: #e8f5e9; padding: 15px; border-radius: 5px;'>");
            out.println("<form action='hospital' method='post' style='display: flex; gap: 10px;'>");
            out.println("<input type='hidden' name='action' value='setInOut'/>");
            out.println("<input type='hidden' name='id' value='" + id + "'/>");
            out.println("<input type='hidden' name='state' value='IN'/>");
            out.println(
                    "<input type='text' name='notes' placeholder='Add check-in notes / doctor observations...' style='flex: 1;'/>");
            out.println("<button type='submit' class='btn btn-in'>✅ Confirm IN</button>");
            out.println(
                    "<button type='button' class='btn' style='background: #999;' onclick=\"document.getElementById('form-"
                            + id + "-in').style.display='none'\">Cancel</button>");
            out.println("</form>");
            out.println("</div>");

            // Check OUT Form
            out.println("<div id='form-" + id
                    + "-out' style='display:none; margin-top: 10px; background: #ffebee; padding: 15px; border-radius: 5px;'>");
            out.println("<form action='hospital' method='post' style='display: flex; gap: 10px;'>");
            out.println("<input type='hidden' name='action' value='setInOut'/>");
            out.println("<input type='hidden' name='id' value='" + id + "'/>");
            out.println("<input type='hidden' name='state' value='OUT'/>");
            out.println(
                    "<input type='text' name='notes' placeholder='Add check-out notes / doctor observations...' style='flex: 1;'/>");
            out.println("<button type='submit' class='btn btn-out'>❌ Confirm OUT</button>");
            out.println(
                    "<button type='button' class='btn' style='background: #999;' onclick=\"document.getElementById('form-"
                            + id + "-out').style.display='none'\">Cancel</button>");
            out.println("</form>");
            out.println("</div>");

            out.println("</div>");
        }

        if (!hasRecords) {
            out.println("<div class='no-data'><h3>No Patients Found</h3></div>");
        }

        out.println(
                "<div style='text-align: center; margin-top: 20px;'><a href='hopadmindashboard.html' style='color: #fa709a; text-decoration: none; font-weight: bold;'>← Back to Dashboard</a></div>");
        out.println("</div></body></html>");
    }

    // ================= SET IN/OUT =================
    private void setInOut(HttpServletRequest req, HttpServletResponse res) throws Exception {

        int id = Integer.parseInt(req.getParameter("id"));
        String state = req.getParameter("state");
        String notes = req.getParameter("notes");
        if (notes == null)
            notes = "";

        Connection con = getConnection();
        PreparedStatement ps = con.prepareStatement(
                "UPDATE appointments SET in_out=?, notes=? WHERE id=?");
        ps.setString(1, state);
        ps.setString(2, state + " - " + notes);
        ps.setInt(3, id);

        ps.executeUpdate();

        res.sendRedirect("hospital?action=managePatients");
    }

    // ================= LOGOUT =================
    private void logout(HttpServletRequest req, HttpServletResponse res) throws Exception {

        HttpSession session = req.getSession(false);
        if (session != null)
            session.invalidate();

        res.sendRedirect("hopindex.html");
    }
}
