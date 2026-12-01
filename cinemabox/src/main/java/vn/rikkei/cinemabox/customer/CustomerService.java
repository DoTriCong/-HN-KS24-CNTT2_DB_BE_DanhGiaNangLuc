package vn.rikkei.cinemabox.customer;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.PageResponse;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setEmail(request.email().trim());
        customer.setPhone(request.phone() == null ? null : request.phone().trim());
        customer.setMemberLevel(request.memberLevel() == null ? "STANDARD" : request.memberLevel());
        
        try {
            customer = customerRepository.save(customer);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage() != null && e.getMessage().contains("customers.email")) {
                throw new EmailAlreadyExistsException("Email đã tồn tại trong hệ thống");
            }
            throw e;
        }
        
        return CustomerResponse.from(customer);
    }

    public CustomerResponse getById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
        return CustomerResponse.from(customer);
    }

    public PageResponse<CustomerResponse> list(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("created_at").descending());
        Page<Customer> customerPage = customerRepository.findAll(pageRequest);
        return PageResponse.from(customerPage.map(CustomerResponse::from));
    }
}
