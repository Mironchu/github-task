package com.pm.gittask;

import java.util.List;

record RepositoryDetails(
        String repositoryName,
        String ownerLogin,
        List<BranchDetails> branches) { }
