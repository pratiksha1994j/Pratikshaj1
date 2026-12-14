FROM mcr.microsoft.com/devcontainers/java:1-21-bookworm
# The base image ships an apt source for Yarn whose signing key has expired.
# Remove it so apt-get (used by the Python and Node features) works.
RUN rm -f /etc/apt/sources.list.d/yarn.list /etc/apt/sources.list.d/yarn*.list
