package com.chamikara.librarymanagement.controller;

import com.chamikara.librarymanagement.dto.MemberFormDto;
import com.chamikara.librarymanagement.entity.Loan;
import com.chamikara.librarymanagement.entity.Member;
import com.chamikara.librarymanagement.enums.LoanStatus;
import com.chamikara.librarymanagement.enums.MemberStatus;
import com.chamikara.librarymanagement.exception.BusinessRuleException;
import com.chamikara.librarymanagement.exception.DuplicateResourceException;
import com.chamikara.librarymanagement.service.LoanService;
import com.chamikara.librarymanagement.service.MemberService;
import com.chamikara.librarymanagement.util.LoanConstants;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/members")
public class MemberController {

    private final MemberService memberService;
    private final LoanService loanService;

    public MemberController(MemberService memberService, LoanService loanService) {
        this.memberService = memberService;
        this.loanService = loanService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) MemberStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "createdAt") String sortBy,
                       @RequestParam(defaultValue = "desc") String sortDir,
                       Model model) {
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Member> members = memberService.searchMembers(keyword, status, pageable);

        model.addAttribute("members", members);
        model.addAttribute("keyword", keyword);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("pageTitle", "Members");
        model.addAttribute("activePage", "members");
        return "members/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        MemberFormDto dto = new MemberFormDto();
        dto.setJoinedDate(LocalDate.now());
        dto.setStatus(MemberStatus.ACTIVE);
        model.addAttribute("memberForm", dto);
        model.addAttribute("pageTitle", "Register Member");
        model.addAttribute("activePage", "members");
        return "members/form";
    }

    @PostMapping("/add")
    public String add(@Valid @ModelAttribute("memberForm") MemberFormDto dto,
                      BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Register Member");
            model.addAttribute("activePage", "members");
            return "members/form";
        }
        try {
            Member member = memberService.createMember(dto);
            redirectAttributes.addFlashAttribute("successMessage", "Member registered successfully");
            return "redirect:/members/" + member.getId();
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", "Register Member");
            model.addAttribute("activePage", "members");
            return "members/form";
        }
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model) {
        Member member = memberService.findById(id);
        List<Loan> allLoans = loanService.findMemberLoans(id);
        List<Loan> activeLoans = loanService.findMemberActiveLoans(id);
        long totalBorrowed = allLoans.size();
        long totalOverdue = allLoans.stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).count();
        BigDecimal outstandingFines = allLoans.stream()
                .filter(l -> l.getStatus() == LoanStatus.OVERDUE || l.getStatus() == LoanStatus.BORROWED)
                .map(l -> LoanConstants.calculateFine(l.getDueDate(), l.getReturnedDate()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("member", member);
        model.addAttribute("activeLoans", activeLoans);
        model.addAttribute("allLoans", allLoans);
        model.addAttribute("totalBorrowed", totalBorrowed);
        model.addAttribute("totalOverdue", totalOverdue);
        model.addAttribute("outstandingFines", outstandingFines);
        model.addAttribute("pageTitle", member.getFullName());
        model.addAttribute("activePage", "members");
        return "members/view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Member member = memberService.findById(id);
        MemberFormDto dto = new MemberFormDto();
        dto.setId(member.getId());
        dto.setMembershipNumber(member.getMembershipNumber());
        dto.setFullName(member.getFullName());
        dto.setEmail(member.getEmail());
        dto.setPhoneNumber(member.getPhoneNumber());
        dto.setAddress(member.getAddress());
        dto.setJoinedDate(member.getJoinedDate());
        dto.setStatus(member.getStatus());
        model.addAttribute("memberForm", dto);
        model.addAttribute("pageTitle", "Edit Member");
        model.addAttribute("activePage", "members");
        return "members/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("memberForm") MemberFormDto dto,
                       BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("pageTitle", "Edit Member");
            model.addAttribute("activePage", "members");
            return "members/form";
        }
        try {
            memberService.updateMember(id, dto);
            redirectAttributes.addFlashAttribute("successMessage", "Member updated successfully");
        } catch (DuplicateResourceException ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            model.addAttribute("pageTitle", "Edit Member");
            model.addAttribute("activePage", "members");
            return "members/form";
        }
        return "redirect:/members/" + id;
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            memberService.deleteMember(id);
            redirectAttributes.addFlashAttribute("successMessage", "Member deleted successfully");
        } catch (BusinessRuleException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/members";
    }
}
