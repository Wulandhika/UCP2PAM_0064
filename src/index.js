require('dotenv').config();

const express = require('express');
const { connectDB, db } = require('./models');
const routes = require('./routes/v1');

const app = express();

app.use(express.json());

// HEALTH CHECK

app.get('/health', async (req, res) => {

  try {

    await db.sequelize.authenticate();

    res.status(200).json({
      status: 'UP',
      message: 'Server and Database are running smoothly',
      timestamp: new Date().toISOString(),
      database: 'Connected'
    });

  } catch (error) {

    res.status(503).json({
      status: 'DOWN',
      message: 'Database connection failed',
      timestamp: new Date().toISOString()
    });
  }
});

// API ROUTES

app.use('/api/v1', routes);

// MENJALANKAN SERVER

const PORT = process.env.PORT || 3000;

const startServer = async () => {

  try {

    await connectDB();

    app.listen(PORT, () => {

      console.log(`Server running on port ${PORT}`);

    });

  } catch (error) {

    console.error(
      'Server gagal dijalankan:',
      error.message
    );

    process.exitCode = 1;
  }
};

startServer();