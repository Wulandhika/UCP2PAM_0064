const { db } = require('../models');

class HewanService {

  // Memastikan hanya data hewan yang boleh diubah
  static getPayload(payload) {
    const allowedFields = [
      'nama',
      'jenis',
      'tanggal_lahir',
      'harga',
      'status'
    ];

    return Object.fromEntries(
      allowedFields
        .filter(field => Object.prototype.hasOwnProperty.call(payload, field))
        .map(field => [field, payload[field]])
    );
  }

  // CREATE
  static async create(userId, payload) {
    return await db.sequelize.transaction(async (t) => {

      const hewan = await db.Hewan.create({
        ...this.getPayload(payload),
        user_id: userId
      }, {
        transaction: t
      });

      return hewan;
    });
  }

  // READ - Semua hewan milik pengguna
  static async getAll(userId) {

    return await db.Hewan.findAll({
      where: {
        user_id: userId
      },
      order: [['createdAt', 'DESC']]
    });
  }

  // READ - Detail hewan milik pengguna
  static async getById(id, userId, transaction = null) {

    const hewan = await db.Hewan.findOne({
      where: {
        id: id,
        user_id: userId
      },
      transaction: transaction
    });

    if (!hewan) {
      const error = new Error('Hewan tidak ditemukan');
      error.statusCode = 404;
      throw error;
    }

    return hewan;
  }

  // UPDATE
  static async update(id, userId, payload) {

    return await db.sequelize.transaction(async (t) => {

      const hewan = await this.getById(
        id,
        userId,
        t
      );

      const updatedHewan = await hewan.update(
        this.getPayload(payload),
        {
          transaction: t
        }
      );

      return updatedHewan;
    });
  }

  // DELETE
  static async delete(id, userId) {

    return await db.sequelize.transaction(async (t) => {

      const hewan = await this.getById(
        id,
        userId,
        t
      );

      await hewan.destroy({
        transaction: t
      });

      return {
        message: 'Data hewan berhasil dihapus'
      };
    });
  }
}

module.exports = HewanService;