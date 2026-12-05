package com.gitexecute.gitexecute.service;

import com.gitexecute.gitexecute.entity.BranchEntity;
import com.gitexecute.gitexecute.entity.RepositoryEntity;
import org.springframework.stereotype.Service;
import com.gitexecute.gitexecute.repository.BranchRepository;
import com.gitexecute.gitexecute.repository.RepositoryRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final RepositoryRepository repositoryRepository;

    public BranchService(BranchRepository branchRepository,
                         RepositoryRepository repositoryRepository) {
        this.branchRepository = branchRepository;
        this.repositoryRepository = repositoryRepository;
    }

    public List<BranchEntity> listByRepository(UUID repositoryId) {
        return branchRepository.findByRepositoryId(repositoryId);
    }

    public BranchEntity createBranch(
            RepositoryEntity repository,
            String branchName
    ) {

        BranchEntity existing =
                branchRepository
                        .findByRepositoryAndName(
                                repository,
                                branchName
                        )
                        .orElse(null);

        if (existing != null) {
            return existing;
        }

        BranchEntity branch =
                new BranchEntity();

        branch.setName(branchName);

        branch.setRepository(repository);

        branch.setCreatedAt(LocalDateTime.now());

        return branchRepository.save(branch);


    }

}