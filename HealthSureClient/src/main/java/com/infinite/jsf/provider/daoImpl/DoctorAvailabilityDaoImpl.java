package com.infinite.jsf.provider.daoImpl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.Date;
import java.util.List;

import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.tool.hbm2ddl.ConnectionHelper;

import com.infinite.jsf.provider.dao.DoctorAvailabilityDao;
import com.infinite.jsf.provider.model.DoctorAvailability;
import com.infinite.jsf.provider.model.Doctors;
import com.infinite.jsf.util.SessionHelper;

public class DoctorAvailabilityDaoImpl implements DoctorAvailabilityDao {
	
	SessionFactory sf;
	Session session;
	
	@Override
    public String addAvailability(DoctorAvailability availability) {
        sf = SessionHelper.getSessionFactory();
        session = sf.openSession();
        Transaction tx = session.beginTransaction();
        session.save(availability);
        tx.commit();
        session.close();

        return "";
    }

    @Override
    public List<DoctorAvailability> getAvailabilityByDoctor(String doctorId) {
        if (doctorId == null || doctorId.trim().isEmpty()) 
        	return null;

        sf = SessionHelper.getSessionFactory();
        session = sf.openSession();
        Query query = session.getNamedQuery("AvailabilityByDoctor");
        query.setParameter("doctorId", doctorId);
        List<DoctorAvailability> list = query.list();
        session.close();
        return list;
    }

    @Override
    public String generateAvailabilityId() {
    	Session session = null;
        try {
        	sf = SessionHelper.getSessionFactory();
            session = sf.openSession();
            Query query = session.getNamedQuery("AvailabilityId");
            String latestId = (String) query.uniqueResult();

            if (latestId == null) {
                return "AVAIL001";
            } else {
                int num = Integer.parseInt(latestId.substring(5));
                return "AVAIL" + String.format("%03d", num + 1);
            }
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }

    @Override
    public List<DoctorAvailability> getAvailabilityByDateAndDoctor(Date selectedDate, String doctorId) {
        if (selectedDate == null || doctorId == null || doctorId.trim().isEmpty()) {
            return null;
        }

        sf = SessionHelper.getSessionFactory();
        session = sf.openSession();
        Query query = session.getNamedQuery("AvailabilityByDateAndDoctor");
        query.setParameter("selectedDate", selectedDate);
        query.setParameter("doctorId", doctorId);
        List<DoctorAvailability> list = query.list();
        session.close();
        return list;
    }

	@Override
	public String updateAvailability(DoctorAvailability availability) {
		System.out.println("in update method");
		sf = SessionHelper.getSessionFactory();
		session = sf.openSession();
	    Transaction tx = session.beginTransaction();
	    session.update(availability);
	    tx.commit();
	    session.close();
		System.out.println("executed update method");

	    return "";
	}

	@Override
    public Doctors getDoctorById(String doctorId) {
        sf = SessionHelper.getSessionFactory();
        session = sf.openSession();
        Doctors doctor = (Doctors) session.get(Doctors.class, doctorId);
        session.close();
        return doctor;
    }
	
	@Override
	public boolean existsAvailability(String doctorId, Date availableDate) {
	    sf = SessionHelper.getSessionFactory();
	    session = sf.openSession();

	    String hql = "SELECT COUNT(*) FROM DoctorAvailability a " +
	                 "WHERE a.doctor.doctorId = :doctorId " +
	                 "AND a.availableDate = :availableDate";

	    Query query = session.createQuery(hql);
	    query.setParameter("doctorId", doctorId);
	    query.setParameter("availableDate", availableDate);

	    Long count = (Long) query.uniqueResult();

	    session.close();

	    return count != null && count > 0;
	}
	
	@Override
	public boolean isAvailabilityExists(String doctorId, Date availableDate, Time startTime, Time endTime) {
	    sf = SessionHelper.getSessionFactory();
	    session = sf.openSession();
	    
	    try {
	        String hql = "SELECT COUNT(*) FROM DoctorAvailability a " +
	                     "WHERE a.doctor.doctorId = :doctorId " +
	                     "AND a.availableDate = :availableDate " +
	                     "AND a.startTime = :startTime " +
	                     "AND a.endTime = :endTime";
	        
	        Query query = session.createQuery(hql);
	        query.setParameter("doctorId", doctorId);
	        query.setParameter("availableDate", availableDate);
	        query.setParameter("startTime", startTime);
	        query.setParameter("endTime", endTime);
	        
	        Long count = (Long) query.uniqueResult();
	        return count != null && count > 0;
	    } finally {
	        if (session != null) {
	            session.close();
	        }
	    }
	}
	
	
}


