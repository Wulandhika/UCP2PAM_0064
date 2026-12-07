const sequelize = require('../config/database');
const Account = require('./Account.model');
const Hewan = require('./Hewan.model');

// RELASI ACCOUNT DAN HEWAN

Account.hasMany(Hewan, {
  foreignKey: {
    name: 'user_id',
    allowNull: false
  },
  as: 'hewan',
  onDelete: 'RESTRICT',
  onUpdate: 'CASCADE'
});

Hewan.belongsTo(Account, {
  foreignKey: {
    name: 'user_id',
    allowNull: false
  },
  as: 'pemilik',
  onDelete: 'RESTRICT',
  onUpdate: 'CASCADE'
});

// DATABASE

const db = {};

db.sequelize = sequelize;
db.Account = Account;
db.Hewan = Hewan;

// KONEKSI DATABASE

const connectDB = async () => {

  try {

    await sequelize.authenticate();

    console.log('Database Connected...');

    await sequelize.sync();

    console.log('Database Synchronized!');

  } catch (error) {

    console.error('Connection Error:', error);

    throw error;
  }
};

module.exports = { db, connectDB };