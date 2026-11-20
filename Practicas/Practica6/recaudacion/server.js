const express = require('express');
const { graphqlHTTP } = require('express-graphql');
const {
    GraphQLSchema, GraphQLObjectType, GraphQLString,
    GraphQLFloat, GraphQLList, GraphQLNonNull
} = require('graphql');
const { Sequelize, DataTypes } = require('sequelize');
const sequelize = new Sequelize('bd_multas', 'root', '', {
    host: 'localhost',
    dialect: 'mysql'
});
sequelize.authenticate();
const MultaModel = sequelize.define('Multa', {
    codigo: { type: DataTypes.STRING, primaryKey: true },
    ci_conductor: DataTypes.STRING,
    nombre_conductor: DataTypes.STRING,
    fecha: DataTypes.STRING,
    tipo_infraccion: DataTypes.STRING,
    lugar: DataTypes.STRING,
    monto: DataTypes.FLOAT,
    estado: DataTypes.STRING
}, { tableName: 'multas', timestamps: false });
const MultaType = new GraphQLObjectType({
    name: 'Multa',
    fields: () => ({
        codigo: { type: GraphQLString },
        ci_conductor: { type: GraphQLString },
        nombre_conductor: { type: GraphQLString },
        fecha: { type: GraphQLString },
        tipo_infraccion: { type: GraphQLString },
        lugar: { type: GraphQLString },
        monto: { type: GraphQLFloat },
        estado: { type: GraphQLString }
    })
});
const RootQuery = new GraphQLObjectType({
    name: 'RootQuery',
    fields: {
        multas: {
            type: new GraphQLList(MultaType),
            async resolve() {
                return await MultaModel.findAll();
            }
        },
        multa: {
            type: MultaType,
            args: { codigo: { type: new GraphQLNonNull(GraphQLString) } },
            async resolve(parent, args) {
                const multa = await MultaModel.findByPk(args.codigo);
                if (!multa) {
                    throw new Error('La boleta no existe en el sistema');
                }
                return multa;
            }
        },
        validarMultaPago: {
            type: MultaType,
            args: {
                codigo: { type: new GraphQLNonNull(GraphQLString) },
                ci_conductor: { type: new GraphQLNonNull(GraphQLString) }
            },
            async resolve(parent, args) {
                const multa = await MultaModel.findByPk(args.codigo);
                if (!multa) {
                    throw new Error('La boleta no existe');
                }
                if (multa.ci_conductor !== args.ci_conductor) {
                    throw new Error('La boleta no pertenece a este conductor');
                }
                if (multa.estado === 'pagada') {
                    throw new Error('La boleta ya fue pagada previamente');
                }
                if (multa.estado === 'anulada') {
                    throw new Error('La boleta se encuentra anulada');
                }
                return multa;
            }
        }
    }
});
const schema = new GraphQLSchema({ query: RootQuery });
const app = express();
app.use('/graphql', graphqlHTTP({
    schema,
    graphiql: true
}));
app.listen(4000, () => console.log('GraphQL en http://localhost:4000/graphql'));