package com.chaoui.artico.entity;

import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;


@Entity
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Moderator extends User {

    private String publicUsername;
    private boolean visible = true;

    @Override
    public String toString() {
        return "Moderator{" +
                super.toString() +
                ", publicUsername='" + publicUsername + '\'' +
                ", visible=" + visible +
                "} ";
    }
}

