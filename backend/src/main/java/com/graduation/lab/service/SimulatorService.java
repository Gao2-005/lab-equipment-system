package com.graduation.lab.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Service
public class SimulatorService {

    private static final String[] SURNAMES = {"王", "李", "张", "刘", "陈", "杨", "赵", "黄", "周", "吴"};
    private static final String[] GIVEN = {"伟", "芳", "娜", "敏", "静", "磊", "军", "洋", "勇", "艳", "杰", "涛", "明", "超", "霞"};
    private static final String[] PURPOSES = {
            "课程实验", "毕业设计", "科研项目", "竞赛训练", "课程设计", "自主实验",
            "社团活动", "技能练习", "课题测试", "演示汇报"
    };

    private final JdbcTemplate jdbcTemplate;
    private final Random random = new Random();

    private volatile boolean running = false;
    private ScheduledExecutorService executor;

    public SimulatorService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized long seed(int students, int devices, long reservations) {
        int createdStudents = ensureStudents(students);
        int createdDevices = ensureDevices(devices);
        generateReservations(reservations);
        return reservations;
    }

    public synchronized void start(int qps) {
        if (running) {
            return;
        }
        running = true;
        executor = Executors.newSingleThreadScheduledExecutor();
        executor.scheduleAtFixedRate(() -> generateReservations(qps), 0, 1, TimeUnit.SECONDS);
    }

    public synchronized void stop() {
        running = false;
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    public boolean isRunning() {
        return running;
    }

    private int ensureStudents(int target) {
        Long current = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_user WHERE role = 0", Long.class);
        int toCreate = (int) Math.max(0, target - current);
        if (toCreate == 0) {
            return 0;
        }
        List<Object[]> batch = new ArrayList<>();
        for (int i = 0; i < toCreate; i++) {
            int no = (int) (current + i + 1);
            String username = String.format("stu%06d", no);
            String realName = SURNAMES[random.nextInt(SURNAMES.length)] + GIVEN[random.nextInt(GIVEN.length)];
            String userNo = "2024" + String.format("%05d", no);
            batch.add(new Object[]{username, "sim", realName, userNo, 0, 1});
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO sys_user (username, password, real_name, user_no, role, status) VALUES (?, ?, ?, ?, ?, ?)",
                batch);
        return toCreate;
    }

    private int ensureDevices(int target) {
        Long current = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM device", Long.class);
        int toCreate = (int) Math.max(0, target - current);
        if (toCreate == 0) {
            return 0;
        }
        List<Object[]> batch = new ArrayList<>();
        String[] deviceNames = {"示波器", "信号发生器", "光谱仪", "3D打印机", "激光器", "服务器", "显微镜", "分析天平", "离心机", "焊接台"};
        for (int i = 0; i < toCreate; i++) {
            int no = (int) (current + i + 1);
            String deviceNo = String.format("SIM-%05d", no);
            String name = deviceNames[random.nextInt(deviceNames.length)] + "-" + (random.nextInt(50) + 1);
            int categoryId = random.nextInt(5) + 1;
            int labId = random.nextInt(4) + 1;
            int status = random.nextInt(10) < 8 ? 0 : 1;
            batch.add(new Object[]{deviceNo, name, categoryId, labId, status});
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO device (device_no, name, category_id, lab_id, status) VALUES (?, ?, ?, ?, ?)",
                batch);
        return toCreate;
    }

    private void generateReservations(long count) {
        List<Long> deviceIds = jdbcTemplate.queryForList("SELECT id FROM device", Long.class);
        List<Long> studentIds = jdbcTemplate.queryForList("SELECT id FROM sys_user WHERE role = 0", Long.class);
        if (deviceIds.isEmpty() || studentIds.isEmpty()) {
            return;
        }
        List<Object[]> batch = new ArrayList<>();
        for (long i = 0; i < count; i++) {
            Long deviceId = deviceIds.get(random.nextInt(deviceIds.size()));
            Long userId = studentIds.get(random.nextInt(studentIds.size()));
            LocalDateTime start = randomTime();
            int slots = random.nextInt(4) + 1;
            LocalDateTime end = start.plusMinutes(slots * 30L);
            String purpose = PURPOSES[random.nextInt(PURPOSES.length)];
            int status = randomStatus();
            Timestamp createTime = Timestamp.valueOf(start.minusDays(random.nextInt(7)).plusMinutes(random.nextInt(60)));
            batch.add(new Object[]{userId, deviceId, Timestamp.valueOf(start), Timestamp.valueOf(end), purpose, status, createTime});
            if (batch.size() >= 1000) {
                flushBatch(batch);
            }
        }
        flushBatch(batch);
    }

    private void flushBatch(List<Object[]> batch) {
        if (batch.isEmpty()) {
            return;
        }
        jdbcTemplate.batchUpdate(
                "INSERT INTO reservation (user_id, device_id, start_time, end_time, purpose, status, create_time) VALUES (?, ?, ?, ?, ?, ?, ?)",
                batch);
        batch.clear();
    }

    private LocalDateTime randomTime() {
        LocalDateTime now = LocalDateTime.now();
        int dayOffset = random.nextInt(7);
        int hour = random.nextInt(14) + 8;
        int minute = random.nextBoolean() ? 0 : 30;
        return now.minusDays(dayOffset).withHour(hour).withMinute(minute).withSecond(0).withNano(0);
    }

    private int randomStatus() {
        int r = random.nextInt(100);
        if (r < 20) {
            return 0;
        }
        if (r < 70) {
            return 1;
        }
        if (r < 80) {
            return 2;
        }
        if (r < 90) {
            return 3;
        }
        return 4;
    }
}

