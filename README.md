# Payroll Management System

A comprehensive microservices-based Payroll and HR Management System built with Java Spring Boot.

## Architecture

The system consists of the following microservices:

- **Eureka Server** (Port 8761) - Service Discovery
- **API Gateway** (Port 8080) - Entry point with JWT authentication
- **Auth Service** (Port 8081) - User authentication and authorization
- **Employee Service** (Port 8082) - Employee management
- **Payroll Service** (Port 8083) - Payroll processing
- **HR Service** (Port 8084) - HR operations
- **Reporting Service** (Port 8085) - Reports and analytics
- **Notification Service** (Port 8086) - Email/SMS notifications

## Features

### Authentication & Authorization
- JWT-based authentication
- Role-based access control (ADMIN, HR_MANAGER, PAYROLL_MANAGER, EMPLOYEE)
- Secure API endpoints

### Employee Management
- Complete employee lifecycle management
- Department and position tracking
- Employee search and filtering
- Status management (Active, Inactive, Terminated, On Leave)

### Payroll Processing
- Automated payroll calculations
- Overtime and bonus management
- Tax and deduction calculations
- Multiple payroll statuses (Draft, Approved, Processed, Paid)
- Pay period management

### HR Operations
- Leave management
- Performance tracking
- Document management
- Employee onboarding/offboarding

### Reporting & Analytics
- Payroll reports
- Employee analytics
- Department-wise reports
- Custom report generation

## Technology Stack

- **Backend**: Java 17, Spring Boot 3.2.0, Spring Cloud 2023.0.0
- **Database**: H2 (for development), easily configurable for PostgreSQL/MySQL
- **Security**: Spring Security, JWT
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Inter-service Communication**: OpenFeign
- **Build Tool**: Maven
- **Documentation**: OpenAPI/Swagger

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- IDE (IntelliJ IDEA, Eclipse, VS Code)

### Running the Application

1. **Start Eureka Server**
   ```bash
   cd eureka-server
   mvn spring-boot:run
   ```

2. **Start API Gateway**
   ```bash
   cd api-gateway
   mvn spring-boot:run
   ```

3. **Start Auth Service**
   ```bash
   cd auth-service
   mvn spring-boot:run
   ```

4. **Start Employee Service**
   ```bash
   cd employee-service
   mvn spring-boot:run
   ```

5. **Start Payroll Service**
   ```bash
   cd payroll-service
   mvn spring-boot:run
   ```

6. **Start other services as needed**

### API Endpoints

#### Authentication
- `POST /api/auth/signin` - User login
- `POST /api/auth/signup` - User registration

#### Employee Management
- `GET /api/employees` - Get all employees (paginated)
- `POST /api/employees` - Create new employee
- `GET /api/employees/{id}` - Get employee by ID
- `PUT /api/employees/{id}` - Update employee
- `DELETE /api/employees/{id}` - Delete employee
- `GET /api/employees/department/{dept}` - Get employees by department

#### Payroll Management
- `GET /api/payroll` - Get all payroll records
- `POST /api/payroll` - Create payroll record
- `GET /api/payroll/employee/{id}` - Get payroll records for employee
- `PATCH /api/payroll/{id}/status` - Update payroll status
- `GET /api/payroll/cost` - Calculate total payroll cost

### Sample API Usage

1. **Register a new user**
   ```bash
   curl -X POST http://localhost:8080/api/auth/signup \
     -H "Content-Type: application/json" \
     -d '{
       "username": "admin",
       "email": "admin@company.com",
       "password": "password123",
       "role": "ADMIN"
     }'
   ```

2. **Login**
   ```bash
   curl -X POST http://localhost:8080/api/auth/signin \
     -H "Content-Type: application/json" \
     -d '{
       "username": "admin",
       "password": "password123"
     }'
   ```

3. **Create an employee** (use JWT token from login)
   ```bash
   curl -X POST http://localhost:8080/api/employees \
     -H "Content-Type: application/json" \
     -H "Authorization: Bearer YOUR_JWT_TOKEN" \
     -d '{
       "employeeId": "EMP001",
       "firstName": "John",
       "lastName": "Doe",
       "email": "john.doe@company.com",
       "hireDate": "2024-01-15",
       "department": "Engineering",
       "position": "Software Developer",
       "salary": 75000
     }'
   ```

## Database Schema

### Users Table
- id, username, email, password, role, created_at, updated_at

### Employees Table
- id, employee_id, first_name, last_name, email, phone_number, hire_date, department, position, salary, status, manager_id, address, date_of_birth, created_at, updated_at

### Payroll Records Table
- id, employee_id, pay_period_start, pay_period_end, gross_salary, overtime_hours, overtime_rate, overtime_pay, bonus, allowances, tax_deduction, insurance_deduction, other_deductions, net_salary, status, processed_date, created_at, updated_at

## Configuration

Each service can be configured through its `application.yml` file. Key configurations include:

- Database connections
- Eureka server URL
- JWT secret key
- Service ports

## Security

- All API endpoints (except authentication) are secured with JWT tokens
- Role-based access control implemented
- Passwords are encrypted using BCrypt
- CORS enabled for frontend integration

## Monitoring

- Spring Boot Actuator endpoints enabled for health checks
- Service registration with Eureka for monitoring
- Centralized logging capabilities

## Future Enhancements

- Integration with external payroll systems
- Advanced reporting with charts and graphs
- Mobile application support
- Integration with time tracking systems
- Advanced HR workflows
- Document management system
- Performance review modules

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.