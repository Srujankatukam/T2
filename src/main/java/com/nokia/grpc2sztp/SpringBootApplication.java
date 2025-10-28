package com.nokia.grpc2sztp;

import com.nokia.grpc2sztp.config.ConfigurationManager;
import com.nokia.grpc2sztp.interceptor.AuthenticationInterceptor;
import com.nokia.grpc2sztp.service.EventService;
import com.nokia.grpc2sztp.service.LoginServiceImpl;
import com.nokia.grpc2sztp.service.OwnershipVoucherServiceImpl;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Spring Boot Application class that integrates both:
 * - gRPC server (original functionality)
 * - REST API server with User Activity Tracking (new functionality)
 */
@org.springframework.boot.autoconfigure.SpringBootApplication
@EnableAspectJAutoProxy
@ComponentScan(basePackages = "com.nokia.grpc2sztp")
public class SpringBootApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(SpringBootApplication.class);
    
    @Autowired
    private EventService eventService;
    
    private Server grpcServer;
    
    public static void main(String[] args) {
        SpringApplication.run(SpringBootApplication.class, args);
    }
    
    /**
     * Initialize the application and start the gRPC server
     */
    @Bean
    public CommandLineRunner init() {
        return args -> {
            startGrpcServer();
            loadSampleData();
            printStartupInfo();
        };
    }
    
    /**
     * Start the gRPC server
     */
    private void startGrpcServer() {
        try {
            ConfigurationManager config = ConfigurationManager.getInstance();
            int port = config.getGrpcPort();
            
            LoginServiceImpl loginService = new LoginServiceImpl();
            
            grpcServer = ServerBuilder.forPort(port)
                .intercept(new AuthenticationInterceptor())
                .addService(loginService)
                .addService(new OwnershipVoucherServiceImpl())
                .build()
                .start();
                
            logger.info("gRPC Server started on port {}", port);
            
            // Add shutdown hook
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                logger.info("*** Shutting down gRPC server since JVM is shutting down");
                try {
                    stopGrpcServer();
                } catch (InterruptedException e) {
                    logger.error("Error during server shutdown", e);
                }
                logger.info("*** Server shut down");
            }));
            
        } catch (IOException e) {
            logger.error("Failed to start gRPC server", e);
            throw new RuntimeException("Failed to start gRPC server", e);
        }
    }
    
    /**
     * Stop the gRPC server
     */
    private void stopGrpcServer() throws InterruptedException {
        if (grpcServer != null) {
            logger.info("Stopping gRPC server...");
            grpcServer.shutdown().awaitTermination(30, TimeUnit.SECONDS);
        }
    }
    
    /**
     * Load sample event data for demonstration
     */
    private void loadSampleData() {
        logger.info("Loading sample event data...");
        
        try {
            // Sample events
            eventService.recordEvent(
                "System Startup",
                "system",
                "SUCCESS",
                "Application started successfully with gRPC and REST servers"
            );
            
            eventService.recordEvent(
                "User Login",
                "admin@nokia.com",
                "SUCCESS",
                "User authenticated via gRPC LoginService"
            );
            
            eventService.recordEvent(
                "Ownership Voucher Request",
                "admin@nokia.com",
                "SUCCESS",
                "Retrieved ownership voucher for device SN123456"
            );
            
            eventService.recordEvent(
                "API Health Check",
                "monitoring-system",
                "SUCCESS",
                "All services operational"
            );
            
            eventService.recordEvent(
                "Database Connection",
                "system",
                "SUCCESS",
                "Connected to H2 in-memory database"
            );
            
            logger.info("Sample event data loaded successfully");
            
        } catch (Exception e) {
            logger.warn("Could not load sample data", e);
        }
    }
    
    /**
     * Print startup information
     */
    private void printStartupInfo() {
        System.out.println("\n" +
            "╔═══════════════════════════════════════════════════════════════════════╗\n" +
            "║              gRPC2SZTP Application Started Successfully               ║\n" +
            "╚═══════════════════════════════════════════════════════════════════════╝\n" +
            "\n" +
            "🚀 gRPC Server:\n" +
            "   - Port: " + ConfigurationManager.getInstance().getGrpcPort() + "\n" +
            "   - Services: LoginService, OwnershipVoucherService\n" +
            "\n" +
            "🌐 REST API Server:\n" +
            "   - Port: 8080 (default)\n" +
            "   - Endpoints:\n" +
            "     • GET  /user/activity           - List all events (with filters)\n" +
            "     • POST /user/activity           - Record new event\n" +
            "     • GET  /user/activity/health    - Health check\n" +
            "\n" +
            "📊 User Activity Tracking:\n" +
            "   - Database: H2 in-memory (event_table)\n" +
            "   - Auto-tracking: Enabled via AOP\n" +
            "   - Sample data: Loaded\n" +
            "\n" +
            "🔍 H2 Console:\n" +
            "   - URL: http://localhost:8080/h2-console\n" +
            "   - JDBC URL: jdbc:h2:mem:grpc2sztp\n" +
            "   - Username: sa\n" +
            "   - Password: (empty)\n" +
            "\n" +
            "📖 Example API Calls:\n" +
            "   curl http://localhost:8080/user/activity\n" +
            "   curl http://localhost:8080/user/activity?triggered_by=admin@nokia.com\n" +
            "   curl http://localhost:8080/user/activity?event_name=User+Login\n" +
            "\n" +
            "Press Ctrl+C to stop the application\n" +
            "═══════════════════════════════════════════════════════════════════════\n"
        );
    }
}
