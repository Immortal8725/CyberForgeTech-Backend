package com.cyberforgetech.portfolio;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface PortfolioProjectRepository extends JpaRepository<PortfolioProject, String> {
  List<PortfolioProject> findAllByOrderBySortOrderAscNameAsc();
}
