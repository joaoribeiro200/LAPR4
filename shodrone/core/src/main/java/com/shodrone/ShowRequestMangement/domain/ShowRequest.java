
package com.shodrone.ShowRequestMangement.domain;
import com.shodrone.customermanagement.domain.valueobjects.VATNumber;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;


@Entity
@Table(name = "showRequests")
public class ShowRequest implements AggregateRoot<Long> {

    @Id
    @GeneratedValue
    private Long id;
    private String date;
    private String time;

    private String proposal;
    private String location;
    private String status;
    private Long duration;

    @Embedded
    private VATNumber vatCostumer;

    public ShowRequest(Long id, String date, String time,String proposal, String location, String status, Long duration, VATNumber vatCostumer) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.proposal = proposal;
        this.location = location;
        this.status = status;
        this.duration = duration;
        this.vatCostumer = vatCostumer;
    }

    public ShowRequest() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getProposal() {
        return proposal;
    }

    public void setProposal(String proposal) {
        this.proposal = proposal;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }

    public VATNumber getVatCostumer() {
        return vatCostumer;
    }

    public void setVatCostumer(VATNumber vatCostumer) {
        this.vatCostumer = vatCostumer;
    }

    @Override
    public String toString() {
        return "ShowRequest{" +
                "id=" + id +
                ", date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", proposal='" + proposal + '\'' +
                ", location='" + location + '\'' +
                ", status='" + status + '\'' +
                ", duration=" + duration +
                ", vatCostumer=" + vatCostumer +
                '}';
    }

    @Override
    public boolean sameAs(Object other) {
        return false;
    }

    @Override
    public Long identity() {
        return id;
    }
}
