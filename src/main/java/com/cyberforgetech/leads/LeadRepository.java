package com.cyberforgetech.leads;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface LeadRepository extends JpaRepository<Lead, UUID> {}
