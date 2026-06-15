package ma.emsi.service.cabinetService.impl;

import java.time.LocalDateTime;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import ma.emsi.common.utils.consoleLog.ConsoleLogger;
import ma.emsi.common.utils.RepoFactory;
import ma.emsi.entities.modules.cabinet.CabinetMedical;
import ma.emsi.entities.modules.cabinet.Charges;
import ma.emsi.entities.modules.cabinet.Revenues;
import ma.emsi.entities.modules.cabinet.Statistiques;
import ma.emsi.repository.api.CabinetMedicalRepo;
import ma.emsi.repository.api.ChargesRepo;
import ma.emsi.repository.api.RevenuesRepo;
import ma.emsi.repository.api.StatistiquesRepo;
import ma.emsi.service.common.Transaction;
import ma.emsi.service.cabinetService.api.CabinetService;

@Data
@AllArgsConstructor
public class CabinetServiceImpl implements CabinetService {

    private final RepoFactory<CabinetMedicalRepo> cabinetRepoFactory;
    private final RepoFactory<ChargesRepo> chargesRepoFactory;
    private final RepoFactory<RevenuesRepo> revenuesRepoFactory;
    private final RepoFactory<StatistiquesRepo> statistiquesRepoFactory;

    @Override
    public List<CabinetMedical> findAllCabinets() {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            return cabinetRepo.findAll();
        });
    }

    @Override
    public CabinetMedical loadCabinetComplete(Long cabinetId) {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            ChargesRepo chargesRepo = chargesRepoFactory.create(cnx);
            RevenuesRepo revenuesRepo = revenuesRepoFactory.create(cnx);
            StatistiquesRepo statistiquesRepo = statistiquesRepoFactory.create(cnx);
            
            CabinetMedical cabinet = cabinetRepo.findById(cabinetId);
            if (cabinet != null) {
                List<Charges> charges = chargesRepo.findByCabinetId(cabinetId);
                List<Revenues> revenues = revenuesRepo.findByCabinetId(cabinetId);
                List<Statistiques> statistiques = statistiquesRepo.findByCabinetId(cabinetId);
                
                cabinet.setCharges(charges);
                cabinet.setRevenues(revenues);
                cabinet.setStatistiques(statistiques);
            }
            return cabinet;
        });
    }

    @Override
    public CabinetMedical saveCabinet(CabinetMedical cabinet) {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            
            if (cabinet.getId() == null) {
                // Vérifier l'unicité de l'email
                if (cabinet.getEmail() != null && !cabinet.getEmail().isBlank()) {
                    if (cabinetRepo.existsByEmail(cabinet.getEmail())) {
                        throw new IllegalArgumentException("Un cabinet avec cet email existe déjà");
                    }
                }
                
                // Vérifier l'unicité du CIN
                if (cabinet.getCin() != null && !cabinet.getCin().isBlank()) {
                    if (cabinetRepo.existsByCin(cabinet.getCin())) {
                        throw new IllegalArgumentException("Un cabinet avec ce CIN existe déjà");
                    }
                }
                
                cabinetRepo.create(cabinet);
            } else {
                cabinetRepo.update(cabinet);
            }
            ConsoleLogger.info("Cabinet sauvegardé avec succès: " + cabinet.getId());
            return cabinet;
        });
    }

    @Override
    public void deleteCabinet(Long cabinetId) {
        Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            cabinetRepo.deleteById(cabinetId);
            ConsoleLogger.info("Cabinet supprimé: " + cabinetId);
            return null;
        });
    }

    @Override
    public Charges addCharge(Long cabinetId, Charges charge) {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            ChargesRepo chargesRepo = chargesRepoFactory.create(cnx);
            
            CabinetMedical cabinet = cabinetRepo.findById(cabinetId);
            if (cabinet == null) {
                throw new IllegalArgumentException("Cabinet non trouvé avec l'ID: " + cabinetId);
            }
            charge.setCabinet(cabinet);
            chargesRepo.create(charge);
            ConsoleLogger.info("Charge ajoutée au cabinet: " + cabinetId);
            return charge;
        });
    }

    @Override
    public Revenues addRevenue(Long cabinetId, Revenues revenue) {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            RevenuesRepo revenuesRepo = revenuesRepoFactory.create(cnx);
            
            CabinetMedical cabinet = cabinetRepo.findById(cabinetId);
            if (cabinet == null) {
                throw new IllegalArgumentException("Cabinet non trouvé avec l'ID: " + cabinetId);
            }
            revenue.setCabinet(cabinet);
            revenuesRepo.create(revenue);
            ConsoleLogger.info("Revenu ajouté au cabinet: " + cabinetId);
            return revenue;
        });
    }

    @Override
    public Statistiques addStatistique(Long cabinetId, Statistiques statistique) {
        return Transaction.initTransaction(cnx -> {
            CabinetMedicalRepo cabinetRepo = cabinetRepoFactory.create(cnx);
            StatistiquesRepo statistiquesRepo = statistiquesRepoFactory.create(cnx);
            
            CabinetMedical cabinet = cabinetRepo.findById(cabinetId);
            if (cabinet == null) {
                throw new IllegalArgumentException("Cabinet non trouvé avec l'ID: " + cabinetId);
            }
            statistique.setCabinet(cabinet);
            statistiquesRepo.create(statistique);
            ConsoleLogger.info("Statistique ajoutée au cabinet: " + cabinetId);
            return statistique;
        });
    }

    @Override
    public List<Charges> getChargesByPeriod(Long cabinetId, LocalDateTime start, LocalDateTime end) {
        return Transaction.initTransaction(cnx -> {
            ChargesRepo chargesRepo = chargesRepoFactory.create(cnx);
            return chargesRepo.findByCabinetIdAndDateBetween(cabinetId, start, end);
        });
    }

    @Override
    public List<Revenues> getRevenuesByPeriod(Long cabinetId, LocalDateTime start, LocalDateTime end) {
        return Transaction.initTransaction(cnx -> {
            RevenuesRepo revenuesRepo = revenuesRepoFactory.create(cnx);
            return revenuesRepo.findByCabinetIdAndDateBetween(cabinetId, start, end);
        });
    }

    @Override
    public Double calculateSolde(Long cabinetId) {
        return Transaction.initTransaction(cnx -> {
            RevenuesRepo revenuesRepo = revenuesRepoFactory.create(cnx);
            ChargesRepo chargesRepo = chargesRepoFactory.create(cnx);
            
            Double totalRevenues = revenuesRepo.sumByCabinetId(cabinetId);
            Double totalCharges = chargesRepo.sumByCabinetId(cabinetId);
            return (totalRevenues != null ? totalRevenues : 0.0) - (totalCharges != null ? totalCharges : 0.0);
        });
    }
}
