package com.klef.sdp.urbanglide.driver.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drivers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Driver {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "driver_id")
    private Long driverId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "vehicle_details", nullable = false)
    private String vehicleDetails;

    @Column(name = "availability", nullable = false)
    private boolean availability;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column
    private boolean onRide = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private DriverStatus status = DriverStatus.OFFLINE;
}
