package rs.ac.uns.ftn.nightowls.onlykicks.controller;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.web.bind.annotation.*;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.entities.User;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.AccountStatus;
import rs.ac.uns.ftn.nightowls.onlykicks.domain.enums.UserRole;
import rs.ac.uns.ftn.nightowls.onlykicks.dto.admin.PagedResponse;
import rs.ac.uns.ftn.nightowls.onlykicks.dto.admin.UserSummaryResponse;
import rs.ac.uns.ftn.nightowls.onlykicks.repository.UserRepository;
import java.time.Instant;
import java.util.Locale;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    private final UserRepository users;
    public AdminUserController(UserRepository users) { this.users = users; }
    @GetMapping
    public PagedResponse<UserSummaryResponse> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(required = false) UserRole role, @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) Instant createdFrom, @RequestParam(required = false) Instant createdTo,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "6") int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("Neispravna paginacija.");
        String query = q.trim().toLowerCase(Locale.ROOT);
        Specification<User> spec = (root, criteria, cb) -> cb.conjunction();
        if (!query.isBlank()) spec = spec.and((root, criteria, cb) -> cb.or(
                cb.like(cb.lower(root.get("firstName")), "%" + query + "%"), cb.like(cb.lower(root.get("lastName")), "%" + query + "%"),
                cb.like(cb.lower(root.get("email")), "%" + query + "%"),
                cb.like(cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))), "%" + query + "%")));
        if (role != null) spec = spec.and((root, criteria, cb) -> cb.equal(root.get("role"), role));
        if (status != null) spec = spec.and((root, criteria, cb) -> cb.equal(root.get("accountStatus"), status));
        if (createdFrom != null) spec = spec.and((root, criteria, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
        if (createdTo != null) spec = spec.and((root, criteria, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
        var results = users.findAll(spec, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(UserSummaryResponse::from);
        return PagedResponse.from(results);
    }
}
