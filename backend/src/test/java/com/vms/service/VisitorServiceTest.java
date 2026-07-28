package com.vms.service;

import com.vms.dto.VisitorRegistrationRequest;
import com.vms.dto.VisitorResponseDto;
import com.vms.entity.Employee;
import com.vms.entity.Visitor;
import com.vms.entity.enums.IdProofType;
import com.vms.entity.enums.VisitorStatus;
import com.vms.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VisitorServiceTest {

    @Mock
    private VisitorRepository visitorRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private VisitorCategoryRepository categoryRepository;

    @Mock
    private BlacklistRepository blacklistRepository;

    @Mock
    private QrCodeService qrCodeService;

    @Mock
    private EmailService emailService;

    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private VisitorService visitorService;

    private Employee mockHost;

    @BeforeEach
    void setUp() {
        mockHost = Employee.builder()
                .id("emp-101")
                .fullName("John Host")
                .email("john@vms.com")
                .departmentId("dept-1")
                .build();
    }

    @Test
    void testRegisterVisitor_Success() {
        VisitorRegistrationRequest request = new VisitorRegistrationRequest();
        request.setFullName("Jane Visitor");
        request.setMobile("9876543210");
        request.setEmail("jane@visitor.com");
        request.setIdProofType(IdProofType.PASSPORT);
        request.setIdNumber("PASS12345");
        request.setPurpose("Official Business");
        request.setHostEmployeeId("emp-101");
        request.setVisitDate(LocalDate.now());
        request.setExpectedTime(LocalTime.now());

        when(blacklistRepository.findByIdNumberAndActiveTrue(any())).thenReturn(Optional.empty());
        when(employeeRepository.findById("emp-101")).thenReturn(Optional.of(mockHost));
        when(qrCodeService.generateQrCodeBase64(any(), anyInt(), anyInt())).thenReturn("data:image/png;base64,mockqr");

        when(visitorRepository.save(any())).thenAnswer(invocation -> {
            Visitor v = invocation.getArgument(0);
            v.setId("vis-999");
            return v;
        });

        VisitorResponseDto dto = visitorService.registerVisitor(request);

        assertNotNull(dto);
        assertEquals("Jane Visitor", dto.getFullName());
        assertEquals(VisitorStatus.PENDING, dto.getStatus());
        verify(visitorRepository, times(1)).save(any());
    }
}
