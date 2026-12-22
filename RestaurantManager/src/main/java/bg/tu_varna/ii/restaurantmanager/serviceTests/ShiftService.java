package bg.tu_varna.ii.restaurantmanager.serviceTests;
import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.Shift;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.ShiftRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class ShiftService {
    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;

    public ShiftService(
            ShiftRepository shiftRepository,
            UserRepository userRepository
    ) {
        this.shiftRepository = shiftRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Shift createShift(
            List<Long> waiterIds,
            LocalDateTime startTime,
            LocalDateTime endTime
    ) {
        if (startTime == null || endTime == null) {
            throw new BusinessRuleException(
                    "Shift start and end times are required."
            );
        }

        if (!startTime.isBefore(endTime)) {
            throw new BusinessRuleException(
                    "Shift start time must be before end time."
            );
        }

        if (waiterIds == null || waiterIds.isEmpty()) {
            throw new BusinessRuleException(
                    "At least one waiter must be assigned to the shift."
            );
        }

        Set<User> waiters = new LinkedHashSet<>();

        for (Long waiterId : waiterIds) {
            if (waiterId == null) {
                throw new BusinessRuleException("Invalid waiter ID.");
            }

            User waiter = userRepository.findById(waiterId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Waiter not found with id: " + waiterId
                            )
                    );

            if (waiter.getRole() != Role.WAITER) {
                throw new BusinessRuleException(
                        "Only users with WAITER role can be assigned to shifts."
                );
            }

            if (!waiter.isEnabled()) {
                throw new BusinessRuleException(
                        "Disabled waiters cannot be assigned to shifts."
                );
            }

            List<Shift> existingShifts = shiftRepository.findByWaiters_Id(waiterId);

            for (Shift existingShift : existingShifts) {
                boolean overlaps =
                        startTime.isBefore(existingShift.getEndTime())
                                && endTime.isAfter(existingShift.getStartTime());

                if (overlaps) {
                    throw new BusinessRuleException(
                            "Waiter already has a shift during this time."
                    );
                }
            }

            waiters.add(waiter);
        }

        return shiftRepository.save(
                new Shift(startTime, endTime, waiters)
        );
    }

    public List<Shift> getShiftsByWaiter(Long waiterId) {
        User waiter = userRepository.findById(waiterId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Waiter not found with id: " + waiterId
                        )
                );

        if (waiter.getRole() != Role.WAITER) {
            throw new BusinessRuleException(
                    "User is not a waiter."
            );
        }

        return shiftRepository.findByWaiters_Id(waiterId);
    }

    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }

    public void deleteShift(long shiftId) {
        Shift shift = shiftRepository.findById(shiftId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Shift not found with id: " + shiftId
                        )
                );

        shiftRepository.delete(shift);
    }
}
