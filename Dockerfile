# Development environment for JavaFX application
FROM eclipse-temurin:21-jdk

# Install necessary packages for GUI applications
RUN apt-get update && \
    apt-get install -y \
    libxext6 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    libfreetype6 \
    libfontconfig1 \
    wget \
    unzip \
    && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /workspace

# JavaFX will need to be configured within the development environment
# The developer should download JavaFX SDK and configure the path

# Copy the project files
COPY . /workspace/

# Default to bash shell for development
CMD ["/bin/bash"]