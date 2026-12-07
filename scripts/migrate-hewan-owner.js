require('dotenv').config();

const { DataTypes, QueryTypes } = require('sequelize');
const { db } = require('../src/models');
const fs = require('fs');
const path = require('path');
const os = require('os');

async function migrate() {

  const sequelize = db.sequelize;
  const queryInterface = sequelize.getQueryInterface();

  try {

    await sequelize.authenticate();

    console.log('Database berhasil terhubung.');

    if (sequelize.getDialect() !== 'mysql') {
      throw new Error('Script ini khusus database MySQL.');
    }

    const accountTable = db.Account.getTableName();
    const hewanTable = db.Hewan.getTableName();

    // ==========================================
    // 1. MEMERIKSA AKUN PEMILIK
    // ==========================================

    const owner = await db.Account.findOne({
      where: {
        username: 'wulanfarm'
      },
      attributes: ['id', 'username'],
      raw: true
    });

    if (!owner) {
      throw new Error('Akun wulanfarm tidak ditemukan.');
    }

    if (
      owner.id !==
      '8df76899-d305-46b6-8916-723bafa4f30f'
    ) {
      throw new Error('ID akun pemilik tidak sesuai.');
    }

    console.log('Pemilik ditemukan:', owner.username);

    // ==========================================
    // 2. MEMERIKSA STRUKTUR DAN DATA
    // ==========================================

    let columns = await queryInterface.describeTable(
      hewanTable
    );

    const hewanLama = await sequelize.query(
      'SELECT * FROM `Hewans`',
      {
        type: QueryTypes.SELECT
      }
    );

    const targetHewan = [
      {
        id: 2,
        nama: 'Sapi Limousin'
      },
      {
        id: 3,
        nama: 'Kambing Etawa'
      }
    ];

    for (const target of targetHewan) {

      const hewan = hewanLama.find(
        item => Number(item.id) === target.id
      );

      if (!hewan || hewan.nama !== target.nama) {
        throw new Error(
          `Data hewan ID ${target.id} tidak sesuai.`
        );
      }

      if (
        hewan.user_id != null &&
        hewan.user_id !== owner.id
      ) {
        throw new Error(
          `Hewan ID ${target.id} sudah memiliki pemilik lain.`
        );
      }
    }

    const dataTidakDikenal = hewanLama.filter(
      hewan =>
        hewan.user_id == null &&
        !targetHewan.some(
          target => target.id === Number(hewan.id)
        )
    );

    if (dataTidakDikenal.length > 0) {
      throw new Error(
        'Ada hewan lain yang belum diketahui pemiliknya.'
      );
    }

    // ==========================================
    // 3. BACKUP DATA SEBELUM MIGRASI
    // ==========================================

    const accounts = await db.Account.findAll({
      attributes: ['id', 'username'],
      raw: true
    });

    const backupDir = fs.mkdtempSync(
      path.join(os.homedir(), 'TernakKU_backup_')
    );

    const backupFile = path.join(
      backupDir,
      'hewan-before-migration.json'
    );

    fs.writeFileSync(
      backupFile,
      JSON.stringify(
        {
          createdAt: new Date().toISOString(),
          accounts,
          hewan: hewanLama
        },
        null,
        2
      ),
      'utf8'
    );

    console.log('Backup data berhasil:');
    console.log(backupFile);

    // ==========================================
    // 4. MENAMBAHKAN KOLOM USER_ID
    // ==========================================

    if (!columns.user_id) {

      await queryInterface.addColumn(
        hewanTable,
        'user_id',
        {
          type: DataTypes.UUID,
          allowNull: true
        }
      );

      console.log('Kolom user_id berhasil ditambahkan.');

    } else {

      console.log('Kolom user_id sudah tersedia.');
    }

    // ==========================================
    // 5. MENETAPKAN PEMILIK HEWAN LAMA
    // ==========================================

    await sequelize.transaction(async transaction => {

      for (const target of targetHewan) {

        await sequelize.query(
          `UPDATE \`Hewans\`
           SET user_id = :ownerId
           WHERE id = :hewanId
           AND nama = :nama
           AND user_id IS NULL`,
          {
            replacements: {
              ownerId: owner.id,
              hewanId: target.id,
              nama: target.nama
            },
            transaction
          }
        );
      }

      const remaining = await sequelize.query(
        'SELECT id FROM `Hewans` WHERE user_id IS NULL',
        {
          type: QueryTypes.SELECT,
          transaction
        }
      );

      if (remaining.length > 0) {
        throw new Error(
          'Masih ada data hewan tanpa pemilik.'
        );
      }
    });

    console.log('Pemilik hewan lama berhasil ditetapkan.');

    // ==========================================
    // 6. MEMASTIKAN USER_ID WAJIB DIISI
    // ==========================================

    columns = await queryInterface.describeTable(
      hewanTable
    );

    if (columns.user_id.allowNull) {

      await queryInterface.changeColumn(
        hewanTable,
        'user_id',
        {
          type: DataTypes.UUID,
          allowNull: false
        }
      );
    }

    console.log('Kolom user_id sudah NOT NULL.');

    // ==========================================
    // 7. MENAMBAHKAN FOREIGN KEY
    // ==========================================

    const foreignKeys = await sequelize.query(
      `SELECT
         CONSTRAINT_NAME,
         REFERENCED_TABLE_NAME,
         REFERENCED_COLUMN_NAME
       FROM information_schema.KEY_COLUMN_USAGE
       WHERE TABLE_SCHEMA = DATABASE()
         AND TABLE_NAME = :tableName
         AND COLUMN_NAME = 'user_id'
         AND REFERENCED_TABLE_NAME IS NOT NULL`,
      {
        replacements: {
          tableName: hewanTable
        },
        type: QueryTypes.SELECT
      }
    );

    const validForeignKey = foreignKeys.some(
      key =>
        key.REFERENCED_TABLE_NAME === accountTable &&
        key.REFERENCED_COLUMN_NAME === 'id'
    );

    if (foreignKeys.length > 0 && !validForeignKey) {
      throw new Error(
        'Foreign key yang tersedia tidak sesuai.'
      );
    }

    if (!validForeignKey) {

      await queryInterface.addConstraint(
        hewanTable,
        {
          fields: ['user_id'],
          type: 'foreign key',
          name: 'fk_hewan_account',

          references: {
            table: accountTable,
            field: 'id'
          },

          onDelete: 'RESTRICT',
          onUpdate: 'CASCADE'
        }
      );

      console.log('Foreign key berhasil ditambahkan.');

    } else {

      console.log('Foreign key sudah tersedia.');
    }

    // ==========================================
    // 8. VERIFIKASI HASIL MIGRASI
    // ==========================================

    const hasil = await sequelize.query(
      `SELECT
         a.username,
         COUNT(h.id) AS total_hewan
       FROM \`Accounts\` a
       LEFT JOIN \`Hewans\` h
         ON h.user_id = a.id
       GROUP BY a.id, a.username
       ORDER BY a.username`,
      {
        type: QueryTypes.SELECT
      }
    );

    console.log('');
    console.log('=================================');
    console.log('MIGRASI DATABASE BERHASIL');
    console.log('=================================');

    console.table(hasil);

    const detail = await sequelize.query(
      `SELECT
         h.id,
         h.nama,
         h.jenis,
         a.username AS pemilik
       FROM \`Hewans\` h
       JOIN \`Accounts\` a
         ON h.user_id = a.id
       ORDER BY h.id`,
      {
        type: QueryTypes.SELECT
      }
    );

    console.table(detail);

  } catch (error) {

    console.error(
      'Migrasi dihentikan:',
      error.message
    );

    process.exitCode = 1;

  } finally {

    await sequelize.close();
  }
}

migrate();