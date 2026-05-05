package com.kartik.atm.service;
import com.kartik.atm.model.Beneficiary;
import com.kartik.atm.model.User;
import com.kartik.atm.repository.BeneficiaryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service @Transactional
public class BeneficiaryService {
    @Autowired private BeneficiaryRepository repo;

    public Beneficiary addBeneficiary(User user, String name, String accountNumber,
                                       String bankName, String ifscCode, String nickname) {
        if (repo.existsByUserIdAndAccountNumber(user.getId(), accountNumber))
            throw new RuntimeException("Beneficiary with this account already exists");
        return repo.save(Beneficiary.builder()
            .user(user).name(name).accountNumber(accountNumber)
            .bankName(bankName).ifscCode(ifscCode).nickname(nickname)
            .status(Beneficiary.BeneficiaryStatus.ACTIVE).build());
    }

    public List<Beneficiary> getActiveBeneficiaries(Long userId) {
        return repo.findByUserIdAndStatus(userId, Beneficiary.BeneficiaryStatus.ACTIVE);
    }

    public List<Beneficiary> getAllBeneficiaries(Long userId) {
        return repo.findByUserId(userId);
    }

    public void deleteBeneficiary(Long id) {
        repo.findById(id).ifPresent(b -> {
            b.setStatus(Beneficiary.BeneficiaryStatus.DELETED);
            repo.save(b);
        });
    }

    public Optional<Beneficiary> findById(Long id) { return repo.findById(id); }
    public long countAll() { return repo.count(); }
}
