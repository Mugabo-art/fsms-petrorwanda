# Build stage
FROM node:18-alpine as build
WORKDIR /app
COPY package*.json ./
RUN npm install
COPY . .
RUN npm run build

# Production stage
FROM nginx:alpine
# Copy the built assets from the build stage to Nginx
COPY --from=build /app/dist /usr/share/nginx/html
# Expose port 80 to the Docker network
EXPOSE 80
# Start Nginx
CMD ["nginx", "-g", "daemon off;"]
