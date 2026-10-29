const express = require('express');
const mysql = require('mysql2');
const cors = require('cors');

const app = express();
app.use(express.json());
app.use(cors());


const db = mysql.createConnection({
    host: '127.0.0.1',
    user: 'root',
    password: '',
    database: 'banco_central_graphql' 
});

db.connect((err) => {
    if (err) {
        console.error('Error al conectar a la base de datos:', err);
        return;
    }
    console.log('Conectado a la base de datos MySQL');
});


app.get('/api/cotizaciones/:fecha', (req, res) => {
    const { fecha } = req.params;
    // Ojo: cambiamos 'cotizaciones' por 'cotizacions' según tu phpMyAdmin
    const query = 'SELECT fecha, cotizacion, cotizacion_oficial FROM cotizacions WHERE fecha = ?';
    
    db.query(query, [fecha], (err, results) => {
        if (err) return res.status(500).json({ error: err.message });
        
        if (results.length === 0) {
            return res.status(404).json({ mensaje: 'No se encontró la cotización para la fecha solicitada' });
        }
        
        res.json(results[0]);
    });
});


app.post('/api/cotizaciones', (req, res) => {
    const { fecha, cotizacion } = req.body;
    
    if (!fecha || !cotizacion) {
        return res.status(400).json({ error: 'La fecha y el monto de la cotización son obligatorios' });
    }

    const cotizacionOficial = 6.97; 
    const query = 'INSERT INTO cotizacions (fecha, cotizacion, cotizacion_oficial) VALUES (?, ?, ?)';

    db.query(query, [fecha, cotizacion, cotizacionOficial], (err, result) => {
        if (err) {
            if (err.code === 'ER_DUP_ENTRY') {
                return res.status(400).json({ error: 'Ya existe una cotización registrada para esta fecha' });
            }
            return res.status(500).json({ error: err.message });
        }
        
        res.status(201).json({
            mensaje: 'Cotización registrada con éxito',
            datos: { fecha, cotizacion, cotizacion_oficial: cotizacionOficial }
        });
    });
});

app.listen(3000, () => {
    console.log('Servidor REST corriendo en http://localhost:3000');
});