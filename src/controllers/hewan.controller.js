const HewanService = require('../services/hewan.service');

// READ - Semua hewan
exports.getMany = async (req, res) => {
  try {

    const data = await HewanService.getAll(
      req.user.id
    );

    res.json({
      success: true,
      message: 'Data berhasil diambil!',
      data
    });

  } catch (err) {

    res.status(err.statusCode || 500).json({
      success: false,
      message: err.message
    });
  }
};

// READ - Detail hewan
exports.getOne = async (req, res) => {
  try {

    const data = await HewanService.getById(
      req.params.id,
      req.user.id
    );

    res.json({
      success: true,
      message: 'Data berhasil diambil!',
      data
    });

  } catch (err) {

    res.status(err.statusCode || 500).json({
      success: false,
      message: err.message
    });
  }
};

// CREATE
exports.create = async (req, res) => {
  try {

    const data = await HewanService.create(
      req.user.id,
      req.body
    );

    res.status(201).json({
      success: true,
      message: 'Data berhasil ditambahkan!',
      data
    });

  } catch (err) {

    res.status(err.statusCode || 400).json({
      success: false,
      message: err.message
    });
  }
};

// UPDATE
exports.update = async (req, res) => {
  try {

    const data = await HewanService.update(
      req.params.id,
      req.user.id,
      req.body
    );

    res.json({
      success: true,
      message: 'Update berhasil',
      data
    });

  } catch (err) {

    res.status(err.statusCode || 400).json({
      success: false,
      message: err.message
    });
  }
};

// DELETE
exports.remove = async (req, res) => {
  try {

    const result = await HewanService.delete(
      req.params.id,
      req.user.id
    );

    res.json({
      success: true,
      ...result
    });

  } catch (err) {

    res.status(err.statusCode || 400).json({
      success: false,
      message: err.message
    });
  }
};