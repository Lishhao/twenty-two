package com.travel.forum.repository;

import com.travel.forum.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    @Query("select r from Report r order by r.status asc, r.createTime desc")
    List<Report> findAllOrderByStatusAscCreateTimeDesc();
}
