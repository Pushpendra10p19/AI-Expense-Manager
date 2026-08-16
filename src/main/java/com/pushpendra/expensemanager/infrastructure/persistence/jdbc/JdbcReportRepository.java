package com.pushpendra.expensemanager.infrastructure.persistence.jdbc;
import com.pushpendra.expensemanager.domain.model.ReportSnapshot; import com.pushpendra.expensemanager.domain.repository.ReportRepository;
public final class JdbcReportRepository implements ReportRepository { private final ReportSnapshotDao dao; public JdbcReportRepository(ReportSnapshotDao dao){this.dao=dao;} public ReportSnapshot save(ReportSnapshot value){return dao.insert(value);} }
